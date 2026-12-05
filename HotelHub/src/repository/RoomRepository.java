package repository;

import room.Room;
import java.util.*;

public interface RoomRepository {

    void save(Room r);

    Optional<Room> findByNumber(int n);

    List<Room> findAll();
}