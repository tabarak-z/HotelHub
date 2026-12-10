package room;

public final class SingleRoomFactory implements RoomFactory {

    public Room create(int n, RoomStatus s) {

        return new SingleRoom(n, s);
    }
}
