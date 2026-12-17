import javax.swing.*;

public class Main {
    public static boolean collisionCheck(Hitbox[] collisions, Hitbox hitbox) {
        for (Hitbox i : collisions)
            if (i.collidesWith(hitbox))
                return true;
        return false;
    }

    public static void main(String[] args) {
        GameWindow gameWindow = new GameWindow();
        gameWindow.setLayout(null);

        SpriteObject mainChara = new SpriteObject("assets/mainChara/down1.png", 300,195, 2);
        gameWindow.add(mainChara.getLabel());
        gameWindow.checkKeyboardInput();

        BackgroundObject background = new BackgroundObject("assets/ruins1.png", 2);
        gameWindow.add(background.getLabel());
        gameWindow.repaint();

        CameraBorders cameraBorder = new CameraBorders(0,0, 720, 80);

        Sprite[] leftWalkSprites = new Sprite[2];
        leftWalkSprites[0] = new Sprite("assets/mainChara/left1.png");
        leftWalkSprites[1] = new Sprite("assets/mainChara/left2.png");

        Sprite[] rightWalkSprites = new Sprite[2];
        rightWalkSprites[0] = new Sprite("assets/mainChara/right1.png");
        rightWalkSprites[1] = new Sprite("assets/mainChara/right2.png");

        Sprite[] upWalkSprites = new Sprite[4];
        upWalkSprites[0] = new Sprite("assets/mainChara/up1.png");
        upWalkSprites[1] = new Sprite("assets/mainChara/up2.png");
        upWalkSprites[2] = new Sprite("assets/mainChara/up3.png");
        upWalkSprites[3] = new Sprite("assets/mainChara/up4.png");

        Sprite[] downWalkSprites = new Sprite[4];
        downWalkSprites[0] = new Sprite("assets/mainChara/down1.png");
        downWalkSprites[1] = new Sprite("assets/mainChara/down2.png");
        downWalkSprites[2] = new Sprite("assets/mainChara/down3.png");
        downWalkSprites[3] = new Sprite("assets/mainChara/down4.png");

        Animation leftWalkAnimation = new Animation(leftWalkSprites, 8);
        Animation rightWalkAnimation = new Animation(rightWalkSprites, 8);
        Animation upWalkAnimation = new Animation(upWalkSprites, 8);
        Animation downWalkAnimation = new Animation(downWalkSprites, 8);

        Hitbox[] collisions = new Hitbox[1];
        collisions[0] = new Hitbox(120, 100, 360, 40);

        Hitbox playerHitbox = new Hitbox(5, 55,30,5);

        enum Direction {
            LEFT, RIGHT, UP, DOWN
        }
        final Direction[] playerDirection = { Direction.DOWN };
        final boolean[] walking = { false };
        final int[] playerPosition = { 300, 195 };

        Timer movementLoop = new Timer(33, e -> {
            playerHitbox.setCoordinates(playerPosition[0] + 5, playerPosition[1] + 55);
            boolean walkLeft = false;
            boolean walkRight = false;
            boolean walkUp = false;
            boolean walkDown = false;

            if (gameWindow.isLeftKeyPressed()) {
                playerHitbox.changeX(-5);
                if (collisionCheck(collisions, playerHitbox))
                    playerHitbox.changeX(5);
                else
                    walkLeft = true;
            }
            else if (gameWindow.isRightKeyPressed()) {
                playerHitbox.changeX(5);
                if (collisionCheck(collisions, playerHitbox))
                    playerHitbox.changeX(-5);
                else
                    walkRight = true;
            }
            if (gameWindow.isUpKeyPressed()) {
                playerHitbox.changeY(-5);
                if (collisionCheck(collisions, playerHitbox)) {
                    playerHitbox.changeY(5);
                    if (gameWindow.isDownKeyPressed()) {
                        playerHitbox.changeY(5);
                        if (collisionCheck(collisions, playerHitbox))
                            playerHitbox.changeY(-5);
                        else
                            walkDown = true;
                    }
                }
                else
                    walkUp = true;
            }
            else if (gameWindow.isDownKeyPressed()) {
                playerHitbox.changeY(5);
                if (collisionCheck(collisions, playerHitbox))
                    playerHitbox.changeY(-5);
                else
                    walkDown = true;
            }

            if (!walkLeft && playerDirection[0] == Direction.LEFT
                    || !walkRight && playerDirection[0] == Direction.RIGHT
                    || !walkUp && playerDirection[0] == Direction.UP
                    || !walkDown && playerDirection[0] == Direction.DOWN) {
                walking[0] = false;
            }

            if (!walking[0]) {
                if (walkLeft) {
                    playerDirection[0] = Direction.LEFT;
                    walking[0] = true;
                } else if (walkRight) {
                    playerDirection[0] = Direction.RIGHT;
                    walking[0] = true;
                } else if (walkUp) {
                    playerDirection[0] = Direction.UP;
                    walking[0] = true;
                } else if (walkDown) {
                    playerDirection[0] = Direction.DOWN;
                    walking[0] = true;
                }
            }

            if (walking[0]) {
                switch (playerDirection[0]) {
                    case LEFT -> mainChara.playAnimation(leftWalkAnimation);
                    case RIGHT -> mainChara.playAnimation(rightWalkAnimation);
                    case UP -> mainChara.playAnimation(upWalkAnimation);
                    case DOWN -> mainChara.playAnimation(downWalkAnimation);
                }
            } else {
                if (gameWindow.isLeftKeyPressed())
                    playerDirection[0] = Direction.LEFT;
                else if (gameWindow.isRightKeyPressed())
                    playerDirection[0] = Direction.RIGHT;
                else if (gameWindow.isUpKeyPressed())
                    playerDirection[0] = Direction.UP;
                else if (gameWindow.isDownKeyPressed())
                    playerDirection[0] = Direction.DOWN;

                switch (playerDirection[0]) {
                    case LEFT -> mainChara.setSprite(leftWalkSprites[0]);
                    case RIGHT -> mainChara.setSprite(rightWalkSprites[0]);
                    case UP -> mainChara.setSprite(upWalkSprites[0]);
                    case DOWN -> mainChara.setSprite(downWalkSprites[0]);
                }

            }

            if (walkLeft) {
                playerPosition[0] -= 5;
            } else if (walkRight) {
                playerPosition[0] += 5;

            }

            if (walkUp) {
                playerPosition[1] -= 5;
            } else if (walkDown) {
                playerPosition[1] += 5;

            }

            int cameraX = -300;
            if (playerPosition[0] - cameraBorder.x1 - 300 < 0) {
                cameraX = cameraBorder.x1 - playerPosition[0];
            } else if (playerPosition[0] - cameraBorder.x2 - 300 > 0) {
                cameraX =  cameraBorder.x2 - playerPosition[0];
            }

            int cameraY = -210;
            if (playerPosition[1] - cameraBorder.y1 - 210 < 0) {
                cameraY = cameraBorder.y1 - playerPosition[1];
            } else if (playerPosition[1] - cameraBorder.y2 - 210 > 0) {
                cameraY =  cameraBorder.y2 - playerPosition[1];
            }

            mainChara.setCoordinates(-cameraX, -cameraY);

            background.updatePosition(playerPosition[0], playerPosition[1], cameraX, cameraY);

            // Toolkit.getDefaultToolkit().sync();
        });


        movementLoop.start();
        System.out.println("test");
//        while (true) {
//            Scanner sc = new Scanner(System.in);
//            System.out.print("Enter in the x coordinate: ");
//            int x = Integer.parseInt(sc.nextLine());
//            System.out.print("Enter in the y coordinate: ");
//            int y = Integer.parseInt(sc.nextLine());
//            mainChara.setCoordinates(x, y);
//        }
    }
}