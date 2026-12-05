package repository;

import model.*;
import java.util.*;

public final class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> data = new LinkedHashMap<>();

    public void save(Booking b) {
        data.put(b.id(), b);
    }

    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<Booking> findAll() {
        return List.copyOf(data.values());
    }

    public void delete(String id) {
        data.remove(id);
    }

    public boolean existsOverlapping(int r, DateRange d) {
        return data.values().stream()
                .anyMatch(b -> b.roomNumber() == r
                        && !List.of("CANCELLED", "NO_SHOW").contains(b.status())
                        && b.dates().overlaps(d));
    }
}