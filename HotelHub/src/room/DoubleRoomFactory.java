package room;

public final class DoubleRoomFactory implements RoomFactory {

    public Room create(int n, RoomStatus s) {
        return new DoubleRoom(n, s);
    }
}
