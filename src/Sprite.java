import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Sprite {
    private BufferedImage image;
    private JLabel label;
    private double size;
    private int width;
    private int height;
    private int offsetX;
    private int offsetY;

    public Sprite(String path, double size, int x, int y) {
        this.size = size;
        this.label = new JLabel();
        try {
            image = ImageIO.read(new File(path));
            setScale(size);
        } catch (IOException e) {
            System.err.printf("Cannot access the sprite at %s.\n", path);
        }
        offsetX = x;
        offsetY = y;
    }

    public Sprite(String path, int x, int y) {
        this(path, 1.0, x , y);
    }

    public Sprite(String path, double size) {
        this(path, size, 0 ,0);
    }

    public Sprite(String path) {
        this(path, 1.0);
    }

    public void setScale(double size) {
        this.size = size;
        if (image == null) { // Avoid exception
            return;
        }
        this.width = Math.max(1, (int) Math.round(image.getWidth() * size));
        this.height = Math.max(1, (int) Math.round(image.getHeight() * size));

        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();
        // Using Nearest Neighbor to keep the sprites looking sharp and pixelated.
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.drawImage(image, 0, 0, width, height, null);
        g2d.dispose();

        label.setIcon(new ImageIcon(scaled));
        label.setBounds(label.getX(), label.getY(), width, height);
    }

    public void setBounds(int x, int y) {
        int a = x + (int) Math.round(offsetX * size);
        int b = y + (int) Math.round(offsetY * size);
        label.setBounds(a, b, width + offsetX, height + offsetY);
    }

    public JLabel getLabel() {
        return label;
    }

    public void setLabel(JLabel label) {
        this.label = label;
    }

    public double getSize() {
        return size;
    }


}