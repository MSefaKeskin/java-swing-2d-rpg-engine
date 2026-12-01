public class BackgroundObject extends SpriteObject {
    private int positionX;
    private int positionY;
    public BackgroundObject(String path, int x, int y, double size) {
        super(path, 0, 0, size);
        positionX = x;
        positionY = y;
    }

    public BackgroundObject(String path, int x, int y) {
        this(path, x, y, 1.0);
    }

    public BackgroundObject(String path, double size) {
        this(path, 0, 0, size);
    }

    public BackgroundObject(String path) {
        this(path, 0, 0, 1.0);
    }

    public void updatePosition(int playerPositionX, int playerPositionY, int cameraOffsetX, int cameraOffsetY) {
        setCoordinates(positionX - (playerPositionX + cameraOffsetX), positionY - (playerPositionY + cameraOffsetY));
    }
}
