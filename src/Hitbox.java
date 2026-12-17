import java.awt.Rectangle;
public class Hitbox {
    private int x, y;
    private int width, height;
    private Rectangle rectangle;

    public Hitbox(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.rectangle = new Rectangle(x, y, width, height);
    }

    public void setCoordinates(int x, int y) {
        this.x = x;
        this.y = y;
        rectangle.setBounds(x, y, width, height);
    }

    public void setX(int x) {
        setCoordinates(x, y);
    }

    public void setY(int y) {
        setCoordinates(x, y);
    }

    public void changeX(int amount) {
        setCoordinates(x + amount, y);
    }

    public void changeY(int amount) {
        setCoordinates(x, y + amount);
    }

    public Rectangle getRectangle() {
        return rectangle;
    }

    public boolean collidesWith(Hitbox otherHitbox) {
        return rectangle.intersects(otherHitbox.getRectangle());
    }


//    public boolean collidesWith(Hitbox h) {
//        return collidesWith()
//    }
}