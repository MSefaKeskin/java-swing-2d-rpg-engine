import java.awt.*;
import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        GameWindow gameWindow = new GameWindow();
        gameWindow.setLayout(null);

        SpriteObject mainChara = new SpriteObject("assets/mainChara/down1.png", 300,195, 2);
        gameWindow.add(mainChara.getLabel());
        gameWindow.checkKeyboardInput();

        SpriteObject background = new SpriteObject("assets/ruins1.png", 2);
        gameWindow.add(background.getLabel());
        gameWindow.repaint();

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


        enum Direction { LEFT, RIGHT, UP, DOWN }
        final Direction[] playerDirection = { Direction.DOWN };
        final boolean[] walking = { false };

        Timer movementLoop = new Timer(33, e -> {
            if (!gameWindow.isLeftKeyPressed() && playerDirection[0] == Direction.LEFT
            || !gameWindow.isRightKeyPressed() && playerDirection[0] == Direction.RIGHT
            || !gameWindow.isUpKeyPressed() && playerDirection[0] == Direction.UP
            || !gameWindow.isDownKeyPressed() && playerDirection[0] == Direction.DOWN) {
                 walking[0] = false;
            }

            if (!walking[0]) {
                if (gameWindow.isLeftKeyPressed()) {
                    playerDirection[0] = Direction.LEFT;
                    walking[0] = true;
                } else if (gameWindow.isRightKeyPressed()) {
                    playerDirection[0] = Direction.RIGHT;
                    walking[0] = true;
                } else if (gameWindow.isUpKeyPressed()) {
                    playerDirection[0] = Direction.UP;
                    walking[0] = true;
                } else if (gameWindow.isDownKeyPressed()) {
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
                switch (playerDirection[0]) {
                    case LEFT -> mainChara.setSprite(new Sprite("assets/mainChara/left1.png"));
                    case RIGHT -> mainChara.setSprite(new Sprite("assets/mainChara/right1.png"));
                    case UP -> mainChara.setSprite(new Sprite("assets/mainChara/up1.png"));
                    case DOWN -> mainChara.setSprite(new Sprite("assets/mainChara/down1.png"));
                }
            }


            if (gameWindow.isLeftKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX() - 5, mainChara.getY());
            } else if (gameWindow.isRightKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX() + 5, mainChara.getY());

            }

            if (gameWindow.isUpKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX(), mainChara.getY() - 5);

            } else if (gameWindow.isDownKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX(), mainChara.getY() + 5);

            }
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