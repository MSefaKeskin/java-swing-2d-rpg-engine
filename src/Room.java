import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Room {
    public static final int DEFAULT_START_X = 300;
    public static final int DEFAULT_START_Y = 195;

    private final List<BackgroundObject> backgrounds;
    private final List<Hitbox> collisions;
    private final List<RoomTransition> roomTransitions;
    private final CameraBorders cameraBorders;
    private final int playerStartX;
    private final int playerStartY;

    public Room(
            BackgroundObject[] backgroundObjects,
            Hitbox[] collisions,
            RoomTransition[] roomTransitions,
            CameraBorders cameraBorders,
            int playerStartX,
            int playerStartY
    ) {
        this.backgrounds = backgroundObjects == null
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(backgroundObjects));
        this.collisions = collisions == null
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(collisions));
        this.roomTransitions = roomTransitions == null
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(roomTransitions));
        this.cameraBorders = cameraBorders != null ? cameraBorders : new CameraBorders(0, 0, 0, 0);
        this.playerStartX = playerStartX;
        this.playerStartY = playerStartY;
    }

    public Room(
            BackgroundObject[] backgroundObjects,
            Hitbox[] collisions,
            RoomTransition[] roomTransitions,
            int playerStartX,
            int playerStartY
    ) {
        this(backgroundObjects, collisions, roomTransitions, new CameraBorders(0, 0, 0, 0), playerStartX, playerStartY);
    }

    public Room(
            BackgroundObject[] backgroundObjects,
            Hitbox[] collisions,
            RoomTransition roomTransition,
            int playerStartX,
            int playerStartY
    ) {
        this(
                backgroundObjects,
                collisions,
                roomTransition == null ? null : new RoomTransition[]{ roomTransition },
                playerStartX,
                playerStartY
        );
    }

    public Room(
            BackgroundObject[] backgroundObjects,
            Hitbox[] collisions,
            RoomTransition[] roomTransitions,
            CameraBorders cameraBorders
    ) {
        this(backgroundObjects, collisions, roomTransitions, cameraBorders, DEFAULT_START_X, DEFAULT_START_Y);
    }

    public Room(BackgroundObject[] backgroundObjects, Hitbox[] collisions, RoomTransition[] roomTransitions) {
        this(backgroundObjects, collisions, roomTransitions, DEFAULT_START_X, DEFAULT_START_Y);
    }

    public Room(BackgroundObject[] backgroundObjects, Hitbox[] collisions, RoomTransition roomTransition) {
        this(backgroundObjects, collisions, roomTransition, DEFAULT_START_X, DEFAULT_START_Y);
    }

    public Room(BackgroundObject backgroundObject, Hitbox[] collisions, CameraBorders cameraBorders) {
        this(new BackgroundObject[]{ backgroundObject }, collisions, null, cameraBorders, DEFAULT_START_X, DEFAULT_START_Y);
    }

    public Room(BackgroundObject backgroundObject, CameraBorders cameraBorders) {
        this(new BackgroundObject[]{ backgroundObject }, null, null, cameraBorders, DEFAULT_START_X, DEFAULT_START_Y);
    }

    public void addRoomTransition(RoomTransition transition) {
        if (transition != null) {
            roomTransitions.add(transition);
        }
    }

    public void addCollision(Hitbox collision) {
        if (collision != null) {
            collisions.add(collision);
        }
    }

    public void addBackground(BackgroundObject background) {
        if (background != null) {
            backgrounds.add(background);
        }
    }

    public boolean collidesWithWall(Hitbox hitbox) {
        for (Hitbox collision : collisions) {
            if (collision.collidesWith(hitbox)) {
                return true;
            }
        }
        return false;
    }

    public RoomTransition findTriggeredTransition(Hitbox hitbox) {
        for (RoomTransition transition : roomTransitions) {
            if (transition.collidesWith(hitbox)) {
                return transition;
            }
        }
        return null;
    }

    public void updateBackgroundPositions(int playerX, int playerY, int cameraX, int cameraY) {
        for (BackgroundObject background : backgrounds) {
            background.updatePosition(playerX, playerY, cameraX, cameraY);
        }
    }

    public List<BackgroundObject> getBackgrounds() {
        return Collections.unmodifiableList(backgrounds);
    }

    public List<Hitbox> getCollisions() {
        return Collections.unmodifiableList(collisions);
    }

    public List<RoomTransition> getRoomTransitions() {
        return Collections.unmodifiableList(roomTransitions);
    }

    public CameraBorders getCameraBorders() {
        return cameraBorders;
    }

    public int getPlayerStartX() {
        return playerStartX;
    }

    public int getPlayerStartY() {
        return playerStartY;
    }
}
