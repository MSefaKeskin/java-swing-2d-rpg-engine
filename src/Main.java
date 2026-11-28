import java.awt.*;
import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        GameWindow gameWindow = new GameWindow();
        gameWindow.setLayout(null);

        SpriteObject mainChara = new SpriteObject("assets/mainChara/down1.png", 2);
        mainChara.setCoordinates(0,0);
        gameWindow.add(mainChara.getLabel());
        gameWindow.checkKeyboardInput();

        Timer movementLoop = new Timer(33, e -> {
            if (gameWindow.isLeftKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX() - 5, mainChara.getY());
                mainChara.setSprite(new Sprite("assets/mainChara/left1.png"));
            } else if (gameWindow.isRightKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX() + 5, mainChara.getY());
                mainChara.setSprite(new Sprite("assets/mainChara/right1.png"));
            }
            if (gameWindow.isUpKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX(), mainChara.getY() - 5);
                mainChara.setSprite(new Sprite("assets/mainChara/up1.png"));
            } else if (gameWindow.isDownKeyPressed()) {
                mainChara.setCoordinates(mainChara.getX(), mainChara.getY() + 5);
                mainChara.setSprite(new Sprite("assets/mainChara/down1.png"));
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