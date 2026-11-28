import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SpriteObject {
    private Sprite sprite;
    private JLabel label;
    private double size;
    private int width;
    private int height;
    private int x;
    private int y;

    public SpriteObject(String path, int x, int y, double size) {
        this.size = size;
        label = new JLabel();
        setSprite(new Sprite(path));
        setCoordinates(x, y);
    }

    public SpriteObject(String path, int x, int y) {
        this(path, x, y, 1.0);
    }

    public SpriteObject(String path, double size) {
        this(path, 0, 0, size);
    }

    public SpriteObject(String path) {
        this(path, 1.0);
    }


    public void setSprite(Sprite sprite) {
        this.sprite = sprite;
        setScale(size);
    }

    public void setScale(double size) {
        this.size = size;
        this.width = Math.max(1, (int) Math.round(sprite.getImage().getWidth() * size));
        this.height = Math.max(1, (int) Math.round(sprite.getImage().getHeight() * size));

        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();
        // Using Nearest Neighbor to keep the sprites looking sharp and pixelated.
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.drawImage(sprite.getImage(), 0, 0, width, height, null);
        g2d.dispose();

        label.setIcon(new ImageIcon(scaled));
        label.setBounds(x, y, width, height);
    }

    public void setCoordinates(int x, int y) {
        this.x = x;
        this.y = y;
        label.setBounds(x, y, width, height);
    }

    public JLabel getLabel() {
        return label;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}