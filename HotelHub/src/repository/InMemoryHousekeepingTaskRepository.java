package repository;

import model.HouseKeepingTask;
import java.util.*;

public final class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {

    private final Map<String, HouseKeepingTask> data = new LinkedHashMap<>();

    public void save(HouseKeepingTask t) {
        data.put(t.id(), t);
    }

    public Optional<HouseKeepingTask> findById(String id) {
        return Optional.ofNullable(data.get(id));}
    public List<HouseKeepingTask> findAll() {
        return List.copyOf(data.values());
    }

    public void delete(String id) {
        data.remove(id);
    }
}