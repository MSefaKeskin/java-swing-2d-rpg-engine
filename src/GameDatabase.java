import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GameDatabase {
    public static final String DEFAULT_DB_PATH = "data/game.db";
    public static final String DEFAULT_INIT_SQL_PATH = "data/init.sql";

    public record PlayerConfig(
            String initialSpritePath,
            double scale,
            int hitboxOffsetX,
            int hitboxOffsetY,
            int hitboxWidth,
            int hitboxHeight,
            Map<Direction, Sprite> idleSprites,
            Map<Direction, Animation> walkAnimations
    ) {}

    public record WorldData(
            Room startingRoom,
            Map<String, Room> rooms
    ) {}

    private final String jdbcUrl;
    private final Path initSqlPath;

    public GameDatabase() {
        this(DEFAULT_DB_PATH, DEFAULT_INIT_SQL_PATH);
    }

    public GameDatabase(String dbPath, String initSqlPath) {
        this.jdbcUrl = "jdbc:sqlite:" + dbPath;
        this.initSqlPath = Path.of(initSqlPath);
    }

    private Connection openConnection() throws SQLException {
        Path dbFile = Path.of(jdbcUrl.substring("jdbc:sqlite:".length()));
        Path parent = dbFile.getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException("Failed to create database directory: " + parent, e);
            }
        }

        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        ensureInitialized(conn);
        return conn;
    }

    private void ensureInitialized(Connection conn) throws SQLException {
        try (Statement check = conn.createStatement();
             ResultSet rs = check.executeQuery(
                     "SELECT 1 FROM sqlite_master WHERE type='table' AND name='rooms'"
             )) {
            if (rs.next()) {
                return;
            }
        }

        if (!Files.exists(initSqlPath)) {
            throw new SQLException("Database is empty and seed script was not found at " + initSqlPath);
        }

        String sqlScript;
        try {
            sqlScript = Files.readString(initSqlPath);
        } catch (IOException e) {
            throw new SQLException("Failed to read seed SQL script at " + initSqlPath, e);
        }

        StringBuilder cleaned = new StringBuilder();
        for (String line : sqlScript.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--") && !trimmed.isEmpty()) {
                cleaned.append(line).append('\n');
            }
        }

        boolean prevAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (Statement stmt = conn.createStatement()) {
            for (String statement : cleaned.toString().split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(prevAutoCommit);
        }
    }

    public PlayerConfig loadPlayerConfig(String entityId) throws SQLException {
        try (Connection conn = openConnection()) {
            String initialSpritePath;
            double scale;
            int hitboxOffsetX;
            int hitboxOffsetY;
            int hitboxWidth;
            int hitboxHeight;

            String entitySql = """
                    SELECT initial_sprite_path, scale, hitbox_offset_x, hitbox_offset_y, hitbox_width, hitbox_height
                    FROM entities
                    WHERE id = ?
                    """;
            try (PreparedStatement ps = conn.prepareStatement(entitySql)) {
                ps.setString(1, entityId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Entity not found in database: " + entityId);
                    }
                    initialSpritePath = rs.getString("initial_sprite_path");
                    scale = rs.getDouble("scale");
                    hitboxOffsetX = rs.getInt("hitbox_offset_x");
                    hitboxOffsetY = rs.getInt("hitbox_offset_y");
                    hitboxWidth = rs.getInt("hitbox_width");
                    hitboxHeight = rs.getInt("hitbox_height");
                }
            }

            Map<Direction, Sprite> idleSprites = new EnumMap<>(Direction.class);
            Map<Direction, Animation> walkAnimations = new EnumMap<>(Direction.class);

            String animSql = """
                    SELECT a.id, a.name, a.frame_delay, f.image_path
                    FROM animations a
                    JOIN animation_frames f ON f.animation_id = a.id
                    WHERE a.entity_id = ?
                    ORDER BY a.id, f.frame_order
                    """;

            Map<String, Integer> frameDelays = new LinkedHashMap<>();
            Map<String, List<Sprite>> frameGroups = new LinkedHashMap<>();

            try (PreparedStatement ps = conn.prepareStatement(animSql)) {
                ps.setString(1, entityId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String animName = rs.getString("name").toUpperCase(Locale.ROOT);
                        int frameDelay = rs.getInt("frame_delay");
                        String imagePath = rs.getString("image_path");

                        frameDelays.putIfAbsent(animName, frameDelay);
                        frameGroups.computeIfAbsent(animName, k -> new ArrayList<>())
                                .add(new Sprite(imagePath));
                    }
                }
            }

            for (Direction direction : Direction.values()) {
                List<Sprite> frames = frameGroups.get(direction.name());
                if (frames == null || frames.isEmpty()) {
                    throw new IllegalStateException(
                            "Missing animation frames for entity '" + entityId + "' direction " + direction
                    );
                }
                Sprite[] frameArray = frames.toArray(new Sprite[0]);
                idleSprites.put(direction, frameArray[0]);
                walkAnimations.put(direction, new Animation(frameArray, frameDelays.get(direction.name())));
            }

            return new PlayerConfig(
                    initialSpritePath,
                    scale,
                    hitboxOffsetX,
                    hitboxOffsetY,
                    hitboxWidth,
                    hitboxHeight,
                    Collections.unmodifiableMap(idleSprites),
                    Collections.unmodifiableMap(walkAnimations)
            );
        }
    }

    public WorldData loadWorld() throws SQLException {
        try (Connection conn = openConnection()) {
            Map<String, Room> rooms = loadRooms(conn);
            if (rooms.isEmpty()) {
                throw new IllegalStateException("No rooms found in database.");
            }

            Room startingRoom = findStartingRoom(conn, rooms);
            loadRoomBackgrounds(conn, rooms);
            loadRoomCollisions(conn, rooms);
            loadRoomTransitions(conn, rooms);

            return new WorldData(startingRoom, Collections.unmodifiableMap(rooms));
        }
    }

    private Map<String, Room> loadRooms(Connection conn) throws SQLException {
        Map<String, Room> rooms = new LinkedHashMap<>();
        String sql = """
                SELECT id, player_start_x, player_start_y, cam_x1, cam_y1, cam_x2, cam_y2
                FROM rooms
                ORDER BY is_starting_room DESC, id
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                CameraBorders borders = new CameraBorders(
                        rs.getInt("cam_x1"),
                        rs.getInt("cam_y1"),
                        rs.getInt("cam_x2"),
                        rs.getInt("cam_y2")
                );
                Room room = new Room(
                        null,
                        null,
                        (RoomTransition[]) null,
                        borders,
                        rs.getInt("player_start_x"),
                        rs.getInt("player_start_y")
                );
                rooms.put(id, room);
            }
        }
        return rooms;
    }

    private Room findStartingRoom(Connection conn, Map<String, Room> rooms) throws SQLException {
        String sql = "SELECT id FROM rooms WHERE is_starting_room = 1 LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rooms.get(rs.getString("id"));
            }
        }
        return rooms.values().iterator().next();
    }

    private void loadRoomBackgrounds(Connection conn, Map<String, Room> rooms) throws SQLException {
        String sql = """
                SELECT room_id, image_path, pos_x, pos_y, scale
                FROM room_backgrounds
                ORDER BY room_id, layer_order, id
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Room room = rooms.get(rs.getString("room_id"));
                if (room != null) {
                    room.addBackground(new BackgroundObject(
                            rs.getString("image_path"),
                            rs.getInt("pos_x"),
                            rs.getInt("pos_y"),
                            rs.getDouble("scale")
                    ));
                }
            }
        }
    }

    private void loadRoomCollisions(Connection conn, Map<String, Room> rooms) throws SQLException {
        String sql = """
                SELECT room_id, x, y, width, height
                FROM room_collisions
                ORDER BY room_id, id
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Room room = rooms.get(rs.getString("room_id"));
                if (room != null) {
                    room.addCollision(new Hitbox(
                            rs.getInt("x"),
                            rs.getInt("y"),
                            rs.getInt("width"),
                            rs.getInt("height")
                    ));
                }
            }
        }
    }

    private void loadRoomTransitions(Connection conn, Map<String, Room> rooms) throws SQLException {
        String sql = """
                SELECT from_room_id, to_room_id, x, y, width, height, transfer_x, transfer_y
                FROM room_transitions
                ORDER BY from_room_id, id
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Room fromRoom = rooms.get(rs.getString("from_room_id"));
                Room toRoom = rooms.get(rs.getString("to_room_id"));
                if (fromRoom != null && toRoom != null) {
                    fromRoom.addRoomTransition(new RoomTransition(
                            toRoom,
                            rs.getInt("x"),
                            rs.getInt("y"),
                            rs.getInt("width"),
                            rs.getInt("height"),
                            rs.getInt("transfer_x"),
                            rs.getInt("transfer_y")
                    ));
                }
            }
        }
    }
}
