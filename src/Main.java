import java.awt.*;
import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        GameWindow gameWindow = new GameWindow();
        gameWindow.setLayout(null);

        SpriteObject mainChara = new SpriteObject("assets/mainChara/down1.png", 300,195, 2);
        gameWindow.add(mainChara.getLabel());
        gameWindow.checkKeyboardInput();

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


        Timer movementLoop = new Timer(33, e -> {
            if (gameWindow.isLeftKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX() - 5, mainChara.getY());
                mainChara.playAnimation(leftWalkAnimation);
            } else if (gameWindow.isRightKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX() + 5, mainChara.getY());
                mainChara.playAnimation(rightWalkAnimation);
            }
            if (gameWindow.isUpKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX(), mainChara.getY() - 5);
                mainChara.playAnimation(upWalkAnimation);
            } else if (gameWindow.isDownKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX(), mainChara.getY() + 5);
                mainChara.playAnimation(downWalkAnimation);
            }
            Toolkit.getDefaultToolkit().sync();
        });
        movementLoop.start();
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