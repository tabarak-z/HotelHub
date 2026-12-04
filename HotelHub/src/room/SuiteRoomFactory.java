package room;

public final class SuiteRoomFactory implements RoomFactory {
    @Override public Room create(int roomNumber, RoomStatus status) {
        return new SuiteRoom(roomNumber, status);
    }
}