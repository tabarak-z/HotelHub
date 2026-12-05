package room;

public interface RoomFactory {

    Room create(int number, RoomStatus status);
}
