PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS entities (
    id TEXT PRIMARY KEY,
    initial_sprite_path TEXT NOT NULL,
    scale REAL NOT NULL DEFAULT 1.0,
    hitbox_offset_x INTEGER NOT NULL DEFAULT 0,
    hitbox_offset_y INTEGER NOT NULL DEFAULT 0,
    hitbox_width INTEGER NOT NULL DEFAULT 1,
    hitbox_height INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS animations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    entity_id TEXT NOT NULL,
    name TEXT NOT NULL,
    frame_delay INTEGER NOT NULL DEFAULT 1,
    UNIQUE (entity_id, name),
    FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS animation_frames (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    animation_id INTEGER NOT NULL,
    frame_order INTEGER NOT NULL,
    image_path TEXT NOT NULL,
    UNIQUE (animation_id, frame_order),
    FOREIGN KEY (animation_id) REFERENCES animations(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS rooms (
    id TEXT PRIMARY KEY,
    is_starting_room INTEGER NOT NULL DEFAULT 0,
    player_start_x INTEGER NOT NULL DEFAULT 300,
    player_start_y INTEGER NOT NULL DEFAULT 195,
    cam_x1 INTEGER NOT NULL DEFAULT 0,
    cam_y1 INTEGER NOT NULL DEFAULT 0,
    cam_x2 INTEGER NOT NULL DEFAULT 0,
    cam_y2 INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS room_backgrounds (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id TEXT NOT NULL,
    image_path TEXT NOT NULL,
    pos_x INTEGER NOT NULL DEFAULT 0,
    pos_y INTEGER NOT NULL DEFAULT 0,
    scale REAL NOT NULL DEFAULT 1.0,
    layer_order INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS room_collisions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id TEXT NOT NULL,
    x INTEGER NOT NULL,
    y INTEGER NOT NULL,
    width INTEGER NOT NULL,
    height INTEGER NOT NULL,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS room_transitions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    from_room_id TEXT NOT NULL,
    to_room_id TEXT NOT NULL,
    x INTEGER NOT NULL,
    y INTEGER NOT NULL,
    width INTEGER NOT NULL,
    height INTEGER NOT NULL,
    transfer_x INTEGER NOT NULL,
    transfer_y INTEGER NOT NULL,
    FOREIGN KEY (from_room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (to_room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

-- Player entity & directional walk animations
INSERT INTO entities (id, initial_sprite_path, scale, hitbox_offset_x, hitbox_offset_y, hitbox_width, hitbox_height)
VALUES ('mainChara', 'assets/mainChara/down1.png', 2.0, 5, 40, 30, 20);

INSERT INTO animations (id, entity_id, name, frame_delay) VALUES
    (1, 'mainChara', 'LEFT', 8),
    (2, 'mainChara', 'RIGHT', 8),
    (3, 'mainChara', 'UP', 8),
    (4, 'mainChara', 'DOWN', 8);

INSERT INTO animation_frames (animation_id, frame_order, image_path) VALUES
    (1, 0, 'assets/mainChara/left1.png'),
    (1, 1, 'assets/mainChara/left2.png'),
    (2, 0, 'assets/mainChara/right1.png'),
    (2, 1, 'assets/mainChara/right2.png'),
    (3, 0, 'assets/mainChara/up1.png'),
    (3, 1, 'assets/mainChara/up2.png'),
    (3, 2, 'assets/mainChara/up3.png'),
    (3, 3, 'assets/mainChara/up4.png'),
    (4, 0, 'assets/mainChara/down1.png'),
    (4, 1, 'assets/mainChara/down2.png'),
    (4, 2, 'assets/mainChara/down3.png'),
    (4, 3, 'assets/mainChara/down4.png');

-- Rooms
INSERT INTO rooms (id, is_starting_room, player_start_x, player_start_y, cam_x1, cam_y1, cam_x2, cam_y2) VALUES
    ('ruins1', 1, 300, 195, 0, 0, 720, 80),
    ('ruins2', 0, 300, 195, 0, 0, 0, 160),
    ('ruins3', 0, 300, 195, 0, 0, 0, 440),
    ('end', 0, 9999, 9999, 0, 0, 0, 0);

-- Room backgrounds
INSERT INTO room_backgrounds (room_id, image_path, pos_x, pos_y, scale, layer_order) VALUES
    ('ruins1', 'assets/ruins/ruins1.png', 0, 0, 2.0, 0),
    ('ruins2', 'assets/ruins/ruins2.png', 0, 0, 2.0, 0),
    ('ruins3', 'assets/ruins/ruins3.png', 0, 0, 2.0, 0),
    ('end', 'assets/ruins/end-screen.png', 0, 0, 1.0, 0);

-- Room collisions
INSERT INTO room_collisions (room_id, x, y, width, height) VALUES
    ('ruins1', 120, 100, 360, 20),
    ('ruins1', 0, 160, 40, 200),
    ('ruins1', 0, 100, 120, 60),
    ('ruins1', 480, 100, 120, 60),
    ('ruins1', 560, 160, 40, 160),
    ('ruins1', 560, 280, 640, 40),
    ('ruins1', 0, 360, 80, 40),
    ('ruins1', 40, 400, 80, 40),
    ('ruins1', 80, 440, 80, 40),
    ('ruins1', 160, 480, 320, 40),
    ('ruins1', 440, 440, 80, 40),
    ('ruins1', 480, 400, 880, 40),
    ('ruins1', 1280, 280, 80, 40),
    ('ruins1', 1320, 320, 40, 80),
    ('ruins2', 0, 100, 280, 80),
    ('ruins2', 360, 100, 280, 80),
    ('ruins2', 0, 620, 280, 80),
    ('ruins2', 360, 620, 280, 80),
    ('ruins2', 0, 0, 80, 640),
    ('ruins2', 560, 0, 80, 640),
    ('ruins3', 0, 360, 120, 560),
    ('ruins3', 520, 360, 120, 560),
    ('ruins3', 0, 0, 80, 360),
    ('ruins3', 560, 0, 80, 360),
    ('ruins3', 0, 120, 300, 80),
    ('ruins3', 340, 120, 300, 80),
    ('ruins3', 200, 240, 40, 100),
    ('ruins3', 400, 240, 40, 100),
    ('ruins3', 240, 240, 160, 40),
    ('ruins3', 120, 800, 160, 120),
    ('ruins3', 360, 800, 160, 120);

-- Room transitions
INSERT INTO room_transitions (from_room_id, to_room_id, x, y, width, height, transfer_x, transfer_y) VALUES
    ('ruins1', 'ruins2', 1200, 240, 80, 40, 300, 550),
    ('ruins2', 'ruins3', 280, 100, 80, 40, 300, 800),
    ('ruins2', 'ruins1', 280, 660, 80, 40, 1200, 320),
    ('ruins3', 'ruins2', 260, 900, 80, 40, 300, 140),
    ('ruins3', 'end', 260, 120, 80, 40, 9999, 9999);
