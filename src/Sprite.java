import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Sprite {
    public static final int BASE_WIDTH = 640;
    public static final int BASE_HEIGHT = 480;

    private static double viewportScale = 1.0;
    private static int viewportOffsetX = 0;
    private static int viewportOffsetY = 0;
    private static int renderedWidth = BASE_WIDTH;
    private static int renderedHeight = BASE_HEIGHT;

    private BufferedImage image;
    private JLabel label;
    private ScaledSpriteIcon icon;
    private double size;
    private double appliedViewportScale = -1.0;
    private int width;
    private int height;
    private int offsetX;
    private int offsetY;

    public Sprite(String path, double size, int x, int y) {
        this.size = size;
        this.offsetX = x;
        this.offsetY = y;
        this.label = new JLabel();
        try {
            image = ImageIO.read(new File(path));
            this.icon = new ScaledSpriteIcon(image);
            setScale(size);
        } catch (IOException e) {
            System.err.printf("Cannot access the sprite at %s.\n", path);
        }
    }

    public Sprite(String path, int x, int y) {
        this(path, 1.0, x, y);
    }

    public Sprite(String path, double size) {
        this(path, size, 0, 0);
    }

    public Sprite(String path) {
        this(path, 1.0);
    }

    public static void updateViewport(int viewWidth, int viewHeight) {
        if (viewWidth <= 0 || viewHeight <= 0) {
            return;
        }
        double scaleX = (double) viewWidth / BASE_WIDTH;
        double scaleY = (double) viewHeight / BASE_HEIGHT;
        viewportScale = Math.min(scaleX, scaleY);

        renderedWidth = Math.max(1, (int) Math.round(BASE_WIDTH * viewportScale));
        renderedHeight = Math.max(1, (int) Math.round(BASE_HEIGHT * viewportScale));
        viewportOffsetX = (viewWidth - renderedWidth) / 2;
        viewportOffsetY = (viewHeight - renderedHeight) / 2;
    }

    public static double getViewportScale() {
        return viewportScale;
    }

    public static int getViewportOffsetX() {
        return viewportOffsetX;
    }

    public static int getViewportOffsetY() {
        return viewportOffsetY;
    }

    public static int getRenderedWidth() {
        return renderedWidth;
    }

    public static int getRenderedHeight() {
        return renderedHeight;
    }

    public void setScale(double size) {
        this.size = size;
        updateScaledVisuals();
    }

    private void updateScaledVisuals() {
        if (image == null || icon == null) {
            return;
        }
        double totalScale = size * viewportScale;
        this.width = Math.max(1, (int) Math.round(image.getWidth() * totalScale));
        this.height = Math.max(1, (int) Math.round(image.getHeight() * totalScale));
        this.appliedViewportScale = viewportScale;

        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();
        // Pre-scale once per resize so 30 FPS repaints do a fast 1:1 blit instead of resampling every frame.
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.drawImage(image, 0, 0, width, height, null);
        g2d.dispose();

        icon.setScaledImage(scaled);
        label.setIcon(icon);
        label.setBounds(label.getX(), label.getY(), width, height);
    }

    public void setBounds(int x, int y) {
        if (appliedViewportScale != viewportScale) {
            updateScaledVisuals();
        }
        int scaledX = viewportOffsetX + (int) Math.round((x + offsetX * size) * viewportScale);
        int scaledY = viewportOffsetY + (int) Math.round((y + offsetY * size) * viewportScale);
        label.setBounds(scaledX, scaledY, width, height);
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

    private static class ScaledSpriteIcon implements Icon {
        private BufferedImage scaledImage;

        ScaledSpriteIcon(BufferedImage image) {
            this.scaledImage = image;
        }

        void setScaledImage(BufferedImage scaledImage) {
            this.scaledImage = scaledImage;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.drawImage(scaledImage, x, y, null);
        }

        @Override
        public int getIconWidth() {
            return scaledImage.getWidth();
        }

        @Override
        public int getIconHeight() {
            return scaledImage.getHeight();
        }
    }
}
