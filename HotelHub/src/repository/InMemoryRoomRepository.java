package repository;

import room.*;
import java.util.*;

public final class InMemoryRoomRepository implements RoomRepository {

    private final Map<Integer, Room> data = new LinkedHashMap<>();

    public InMemoryRoomRepository(Collection<Room> rooms) {
        rooms.forEach(this::save);
    }

    public void save(Room r) {
        data.put(r.number(), r);
    }

    public Optional<Room> findByNumber(int n) {
        return Optional.ofNullable(data.get(n));
    }

    public List<Room> findAll() {
        return List.copyOf(data.values());
    }
}