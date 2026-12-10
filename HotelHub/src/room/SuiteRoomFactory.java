package room;

public final class SuiteRoomFactory implements RoomFactory {

    public Room create(int n, RoomStatus s) {

        return new Suite(n, s);
    }
}
