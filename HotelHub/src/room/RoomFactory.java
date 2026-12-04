package room;

public interface RoomFactory {
    Room create(int roomNumber, RoomStatus status);
}
