import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Map;

public class Main {
    private static final int TARGET_FPS = 30;
    private static final int FRAME_DELAY_MS = 1000 / TARGET_FPS; // 33ms (~30 FPS)

    private static final String PLAYER_ENTITY_ID = "mainChara";
    private static final int MOVE_SPEED = 6;
    private static final float FADE_SPEED = 0.1f;

    private static final int CAMERA_CENTER_X = 300;
    private static final int CAMERA_CENTER_Y = 210;

    private enum TransitionState {
        NONE, FADING_OUT, FADING_IN
    }

    private GameWindow gameWindow;
    private SpriteObject mainChara;
    private Hitbox playerHitbox;
    private int hitboxOffsetX;
    private int hitboxOffsetY;

    private Map<Direction, Sprite> idleSprites;
    private Map<Direction, Animation> walkAnimations;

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
        GameDatabase database = new GameDatabase();
        GameDatabase.PlayerConfig playerConfig;
        GameDatabase.WorldData worldData;
        try {
            playerConfig = database.loadPlayerConfig(PLAYER_ENTITY_ID);
            worldData = database.loadWorld();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load game data from SQLite database.", e);
        }

        idleSprites = playerConfig.idleSprites();
        walkAnimations = playerConfig.walkAnimations();
        hitboxOffsetX = playerConfig.hitboxOffsetX();
        hitboxOffsetY = playerConfig.hitboxOffsetY();

        gameWindow = new GameWindow();
        gameWindow.setLayout(null);
        gameWindow.checkKeyboardInput();

        Room startingRoom = worldData.startingRoom();
        mainChara = new SpriteObject(
                playerConfig.initialSpritePath(),
                startingRoom.getPlayerStartX(),
                startingRoom.getPlayerStartY(),
                playerConfig.scale()
        );
        gameWindow.add(mainChara.getLabel());

        playerHitbox = new Hitbox(
                hitboxOffsetX,
                hitboxOffsetY,
                playerConfig.hitboxWidth(),
                playerConfig.hitboxHeight()
        );

        loadRoom(startingRoom, startingRoom.getPlayerStartX(), startingRoom.getPlayerStartY());
        gameWindow.setOnResize(this::handleResize);

        // Swing Timer runs on the Event Dispatch Thread, making it safe for updating Swing components.
        Timer gameLoop = new Timer(FRAME_DELAY_MS, e -> gameTick());
        gameLoop.setCoalesce(true);
        gameLoop.start();
    }

    private void handleResize() {
        if (currentRoom != null) {
            updateCamera();
        }
        gameWindow.repaint();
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
        playerHitbox.setCoordinates(playerX + hitboxOffsetX, playerY + hitboxOffsetY);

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
        playerHitbox.setCoordinates(playerX + hitboxOffsetX, playerY + hitboxOffsetY);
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
