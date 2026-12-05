package model;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    void save(Booking booking);
    Optional<Booking> findById(String id);
    List<Booking> findAll();
    void delete(String id);
    boolean existsOverlapping(int roomNumber, DateRange dates);
}
