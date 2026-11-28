import java.util.ArrayList;

public class Animation {
    private Sprite[] sprites;
    private int animationSpeed; // How many frames to wait.
    private int currentIteration;

    public Animation(Sprite[] sprites, int animationSpeed) {
        this.sprites = sprites;
        this.animationSpeed = animationSpeed;
        currentIteration = 0;
    }

    public Animation(Sprite[] sprites) {
        this(sprites, 1);
    }

    public Sprite iterateAnimation() {
        currentIteration++;
        if (currentIteration >= sprites.length * animationSpeed)
            currentIteration = 0;

        return sprites[currentIteration / animationSpeed];
    }

}
