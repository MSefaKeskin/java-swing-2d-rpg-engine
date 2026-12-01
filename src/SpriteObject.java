import javax.swing.*;

public class SpriteObject {
    private Sprite sprite;
    private int x;
    private int y;

    public SpriteObject(String path, int x, int y, double size) {
        setSprite(new Sprite(path, size));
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
        if (sprite == null) {
            return;
        }
        if (this.sprite != null) {
            JLabel existingLabel = this.sprite.getLabel();
            sprite.setScale(this.sprite.getSize());
            existingLabel.setIcon(sprite.getLabel().getIcon());
            sprite.setLabel(existingLabel);
        }
        this.sprite = sprite;
        this.sprite.setBounds(x, y);
    }

    public void setScale(double size) {
        sprite.setScale(size);
        sprite.setBounds(x, y);
    }

    public void setCoordinates(int x, int y) {
        this.x = x;
        this.y = y;
        sprite.setBounds(x, y);
    }

    public void setX(int x) {
        setCoordinates(x, y);
    }

    public void setY(int y) {
        setCoordinates(x, y);
    }

    public void playAnimation(Animation animation) {
        setSprite(animation.iterateAnimation());
    }

    public JLabel getLabel() {
        return sprite.getLabel();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}