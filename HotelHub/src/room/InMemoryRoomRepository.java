package room;

import java.util.*;

public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> rooms = new LinkedHashMap<>();
    @Override public void save(Room room) { rooms.put(room.getNumber(), Objects.requireNonNull(room)); }
    @Override public Optional<Room> findByNumber(int roomNumber) { return Optional.ofNullable(rooms.get(roomNumber)); }
    @Override public List<Room> findAll() { return List.copyOf(rooms.values()); }
}