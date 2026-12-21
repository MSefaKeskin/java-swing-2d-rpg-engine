import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public class Main {
    private static final int TARGET_FPS = 30;
    private static final int FRAME_DELAY_MS = 1000 / TARGET_FPS; // 33ms (~30 FPS)

    private static final double SPRITE_SCALE = 2.0;
    private static final int MOVE_SPEED = 5;
    private static final int ANIMATION_SPEED = 8;
    private static final float FADE_SPEED = 0.1f;

    private static final int CAMERA_CENTER_X = 300;
    private static final int CAMERA_CENTER_Y = 210;

    private static final int PLAYER_HITBOX_OFFSET_X = 5;
    private static final int PLAYER_HITBOX_OFFSET_Y = 40;
    private static final int PLAYER_HITBOX_WIDTH = 30;
    private static final int PLAYER_HITBOX_HEIGHT = 20;

    private enum Direction {
        LEFT, RIGHT, UP, DOWN
    }

    private enum TransitionState {
        NONE, FADING_OUT, FADING_IN
    }

    private GameWindow gameWindow;
    private SpriteObject mainChara;
    private Hitbox playerHitbox;

    private final Map<Direction, Sprite> idleSprites = new EnumMap<>(Direction.class);
    private final Map<Direction, Animation> walkAnimations = new EnumMap<>(Direction.class);

    private Room currentRoom;
    private Direction playerDirection = Direction.DOWN;
    private boolean walking = false;
    private int playerX;
    private int playerY;

    private TransitionState transitionState = TransitionState.NONE;
    private RoomTransition pendingTransition;
    private float fadeAlpha = 0f;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    private void start() {
        gameWindow = new GameWindow();
        gameWindow.setLayout(null);
        gameWindow.checkKeyboardInput();

        mainChara = new SpriteObject("assets/mainChara/down1.png", Room.DEFAULT_START_X, Room.DEFAULT_START_Y, SPRITE_SCALE);
        gameWindow.add(mainChara.getLabel());

        playerHitbox = new Hitbox(
                PLAYER_HITBOX_OFFSET_X,
                PLAYER_HITBOX_OFFSET_Y,
                PLAYER_HITBOX_WIDTH,
                PLAYER_HITBOX_HEIGHT
        );

        loadAnimations();

        Room startingRoom = buildRooms();
        loadRoom(startingRoom, startingRoom.getPlayerStartX(), startingRoom.getPlayerStartY());

        // Swing Timer runs on the Event Dispatch Thread, making it safe for updating Swing components.
        Timer gameLoop = new Timer(FRAME_DELAY_MS, e -> gameTick());
        gameLoop.setCoalesce(true);
        gameLoop.start();
    }

    private void loadAnimations() {
        registerDirectionAnimation(Direction.LEFT, new String[]{
                "assets/mainChara/left1.png",
                "assets/mainChara/left2.png"
        });
        registerDirectionAnimation(Direction.RIGHT, new String[]{
                "assets/mainChara/right1.png",
                "assets/mainChara/right2.png"
        });
        registerDirectionAnimation(Direction.UP, new String[]{
                "assets/mainChara/up1.png",
                "assets/mainChara/up2.png",
                "assets/mainChara/up3.png",
                "assets/mainChara/up4.png"
        });
        registerDirectionAnimation(Direction.DOWN, new String[]{
                "assets/mainChara/down1.png",
                "assets/mainChara/down2.png",
                "assets/mainChara/down3.png",
                "assets/mainChara/down4.png"
        });
    }

    private void registerDirectionAnimation(Direction direction, String[] framePaths) {
        Sprite[] frames = new Sprite[framePaths.length];
        for (int i = 0; i < framePaths.length; i++) {
            frames[i] = new Sprite(framePaths[i]);
        }
        idleSprites.put(direction, frames[0]);
        walkAnimations.put(direction, new Animation(frames, ANIMATION_SPEED));
    }

    private Room buildRooms() {
        Room room1 = createRuinsRoom1();
        Room room2 = createRuinsRoom2();

        // Transition from room1 doorway into room2 at its transfer coordinates.
        room1.addRoomTransition(new RoomTransition(room2, 1200, 240, 80, 40, 300, 195));

        return room1;
    }

    private Room createRuinsRoom1() {
        BackgroundObject[] backgrounds = {
                new BackgroundObject("assets/ruins1.png", SPRITE_SCALE)
        };
        Hitbox[] collisions = {
                new Hitbox(120, 100, 360, 20),
                new Hitbox(0, 160, 40, 200),
                new Hitbox(0, 100, 120, 60),
                new Hitbox(480, 100, 120, 60),
                new Hitbox(560, 160, 40, 160),
                new Hitbox(560, 280, 640, 40),
                new Hitbox(0, 360, 80, 40),
                new Hitbox(40, 400, 80, 40),
                new Hitbox(80, 440, 80, 40),
                new Hitbox(160, 480, 320, 40),
                new Hitbox(440, 440, 80, 40),
                new Hitbox(480, 400, 880, 40),
                new Hitbox(1280, 280, 80, 40),
                new Hitbox(1320, 320, 40, 80)
        };
        CameraBorders cameraBorders = new CameraBorders(0, 0, 720, 80);

        return new Room(backgrounds, collisions, (RoomTransition[]) null, cameraBorders, 300, 195);
    }

    private Room createRuinsRoom2() {
        BackgroundObject background = new BackgroundObject("assets/ruins2.png", SPRITE_SCALE);
        CameraBorders cameraBorders = new CameraBorders(0, 0, 724, 1380);

        return new Room(background, null, cameraBorders);
    }

    private void gameTick() {
        if (transitionState != TransitionState.NONE) {
            updateTransition();
            return;
        }

        updateMovement();
        checkRoomTransitions();
        updateCamera();
    }

    private void updateMovement() {
        playerHitbox.setCoordinates(playerX + PLAYER_HITBOX_OFFSET_X, playerY + PLAYER_HITBOX_OFFSET_Y);

        boolean walkLeft = false;
        boolean walkRight = false;
        boolean walkUp = false;
        boolean walkDown = false;

        if (gameWindow.isLeftKeyPressed()) {
            walkLeft = tryMove(-MOVE_SPEED, 0);
        } else if (gameWindow.isRightKeyPressed()) {
            walkRight = tryMove(MOVE_SPEED, 0);
        }

        if (gameWindow.isUpKeyPressed()) { // Intentionally recreating the dance glitch.
            walkUp = tryMove(0, -MOVE_SPEED);
            if (!walkUp && gameWindow.isDownKeyPressed()) {
                walkDown = tryMove(0, MOVE_SPEED);
            }
        } else if (gameWindow.isDownKeyPressed()) {
            walkDown = tryMove(0, MOVE_SPEED);
        }

        updateAnimation(walkLeft, walkRight, walkUp, walkDown);

        if (walkLeft) {
            playerX -= MOVE_SPEED;
        } else if (walkRight) {
            playerX += MOVE_SPEED;
        }

        if (walkUp) {
            playerY -= MOVE_SPEED;
        } else if (walkDown) {
            playerY += MOVE_SPEED;
        }
    }

    private boolean tryMove(int dx, int dy) {
        playerHitbox.changeX(dx);
        playerHitbox.changeY(dy);
        if (currentRoom.collidesWithWall(playerHitbox)) {
            playerHitbox.changeX(-dx);
            playerHitbox.changeY(-dy);
            return false;
        }
        return true;
    }

    private void updateAnimation(boolean walkLeft, boolean walkRight, boolean walkUp, boolean walkDown) {
        if (!walkLeft && playerDirection == Direction.LEFT
                || !walkRight && playerDirection == Direction.RIGHT
                || !walkUp && playerDirection == Direction.UP
                || !walkDown && playerDirection == Direction.DOWN) {
            walking = false;
        }

        if (!walking) {
            Direction movedDirection = firstActiveDirection(walkLeft, walkRight, walkUp, walkDown);
            if (movedDirection != null) {
                playerDirection = movedDirection;
                walking = true;
            }
        }

        if (walking) {
            mainChara.playAnimation(walkAnimations.get(playerDirection));
        } else {
            Direction pressedDirection = firstActiveDirection(
                    gameWindow.isLeftKeyPressed(),
                    gameWindow.isRightKeyPressed(),
                    gameWindow.isUpKeyPressed(),
                    gameWindow.isDownKeyPressed()
            );
            if (pressedDirection != null) {
                playerDirection = pressedDirection;
            }
            mainChara.setSprite(idleSprites.get(playerDirection));
        }
    }

    private Direction firstActiveDirection(boolean left, boolean right, boolean up, boolean down) {
        if (left) return Direction.LEFT;
        if (right) return Direction.RIGHT;
        if (up) return Direction.UP;
        if (down) return Direction.DOWN;
        return null;
    }

    private void checkRoomTransitions() {
        RoomTransition triggered = currentRoom.findTriggeredTransition(playerHitbox);
        if (triggered != null && triggered.getRoomToTransfer() != null) {
            pendingTransition = triggered;
            transitionState = TransitionState.FADING_OUT;
            walking = false;
            mainChara.setSprite(idleSprites.get(playerDirection));
        }
    }

    private void updateTransition() {
        if (transitionState == TransitionState.FADING_OUT) {
            fadeAlpha = Math.min(1f, fadeAlpha + FADE_SPEED);
            gameWindow.setFadeAlpha(fadeAlpha);

            if (fadeAlpha >= 1f) {
                loadRoom(
                        pendingTransition.getRoomToTransfer(),
                        pendingTransition.getTransferX(),
                        pendingTransition.getTransferY()
                );
                pendingTransition = null;
                transitionState = TransitionState.FADING_IN;
            }
        } else if (transitionState == TransitionState.FADING_IN) {
            fadeAlpha = Math.max(0f, fadeAlpha - FADE_SPEED);
            gameWindow.setFadeAlpha(fadeAlpha);

            if (fadeAlpha <= 0f) {
                transitionState = TransitionState.NONE;
            }
        }
    }

    private void loadRoom(Room nextRoom, int startX, int startY) {
        Container contentPane = gameWindow.getContentPane();

        if (currentRoom != null) {
            for (BackgroundObject background : currentRoom.getBackgrounds()) {
                contentPane.remove(background.getLabel());
            }
        }

        currentRoom = nextRoom;
        playerX = startX;
        playerY = startY;
        playerHitbox.setCoordinates(playerX + PLAYER_HITBOX_OFFSET_X, playerY + PLAYER_HITBOX_OFFSET_Y);
        walking = false;
        mainChara.setSprite(idleSprites.get(playerDirection));

        for (BackgroundObject background : currentRoom.getBackgrounds()) {
            contentPane.add(background.getLabel());
        }
        contentPane.setComponentZOrder(mainChara.getLabel(), 0);

        updateCamera();
        contentPane.revalidate();
        gameWindow.repaint();
    }

    private void updateCamera() {
        CameraBorders cameraBorder = currentRoom.getCameraBorders();

        int cameraX = -CAMERA_CENTER_X;
        if (playerX - cameraBorder.x1 - CAMERA_CENTER_X < 0) {
            cameraX = cameraBorder.x1 - playerX;
        } else if (playerX - cameraBorder.x2 - CAMERA_CENTER_X > 0) {
            cameraX = cameraBorder.x2 - playerX;
        }

        int cameraY = -CAMERA_CENTER_Y;
        if (playerY - cameraBorder.y1 - CAMERA_CENTER_Y < 0) {
            cameraY = cameraBorder.y1 - playerY;
        } else if (playerY - cameraBorder.y2 - CAMERA_CENTER_Y > 0) {
            cameraY = cameraBorder.y2 - playerY;
        }

        mainChara.setCoordinates(-cameraX, -cameraY);
        currentRoom.updateBackgroundPositions(playerX, playerY, cameraX, cameraY);
    }
}
