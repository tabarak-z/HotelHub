package room;

public final class SingleRoomFactory implements RoomFactory {
    @Override public Room create(int roomNumber, RoomStatus status) {
        return new SingleRoom(roomNumber, status);
    }
}
