package model;

import java.util.List;
import java.util.Optional;

public interface HousekeepingTaskRepository {
    void save(HousekeepingTask task);
    Optional<HousekeepingTask> findById(String id);
    Optional<HousekeepingTask> findByBookingId(String bookingId);
    List<HousekeepingTask> findAll();
    void deleteByBookingId(String bookingId);
}