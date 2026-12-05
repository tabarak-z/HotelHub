package room;

public final class DoubleRoomFactory implements RoomFactory {
    @Override public Room create(int roomNumber, RoomStatus status) {
        return new DoubleRoom(roomNumber, status);
    }
}
