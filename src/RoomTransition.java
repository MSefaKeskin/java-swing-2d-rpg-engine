public class RoomTransition extends Hitbox {
    private final Room roomToTransfer;
    private final int transferX;
    private final int transferY;

    public RoomTransition(Room roomToTransfer, int x, int y, int width, int height, int transferX, int transferY) {
        super(x, y, width, height);
        this.roomToTransfer = roomToTransfer;
        this.transferX = transferX;
        this.transferY = transferY;
    }

    public Room getRoomToTransfer() {
        return roomToTransfer;
    }

    public int getTransferX() {
        return transferX;
    }

    public int getTransferY() {
        return transferY;
    }
}
