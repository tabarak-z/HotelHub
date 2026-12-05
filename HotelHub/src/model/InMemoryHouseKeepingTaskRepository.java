package model;

import java.util.*;

public final class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {
    private final Map<String, HousekeepingTask> tasks = new LinkedHashMap<>();
    @Override public void save(HousekeepingTask task) { tasks.put(task.id(), task); }
    @Override public Optional<HousekeepingTask> findById(String id) { return Optional.ofNullable(tasks.get(id)); }
    @Override public Optional<HousekeepingTask> findByBookingId(String bookingId) {
        return tasks.values().stream().filter(task -> task.booking().getId().equals(bookingId)).findFirst();
    }
    @Override public List<HousekeepingTask> findAll() { return List.copyOf(tasks.values()); }
    @Override public void deleteByBookingId(String bookingId) {
        tasks.values().removeIf(task -> task.booking().getId().equals(bookingId));
    }
}