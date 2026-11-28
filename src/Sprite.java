import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Sprite {
    private BufferedImage image;

    public Sprite(String path) {
        try {
            image = ImageIO.read(new File(path));
        } catch (IOException e) {
            System.err.printf("Cannot access the sprite at %s.\n", path);
        }
    }

    public BufferedImage getImage() {
        return image;
    }
}
