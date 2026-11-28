import java.util.ArrayList;

public class Animation {
    private ArrayList<Sprite> sprites;
    private int animationSpeed; // How many frames to wait.

    public Animation(ArrayList<Sprite> sprites, int animationSpeed) {
        this.sprites = sprites;
        this.animationSpeed = animationSpeed;
    }

    public Animation(ArrayList<Sprite> sprites) {
        this(sprites, 1);
    }
}
