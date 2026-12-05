package repository;

import model.*;
import java.util.*;

public interface BookingRepository {

    void save(Booking b);

    Optional<Booking> findById(String id);

    List<Booking> findAll();

    void delete(String id);

    boolean existsOverlapping(int room, DateRange dates);
}
