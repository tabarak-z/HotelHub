package repository;

import model.HouseKeepingTask;
import java.util.*;

public interface HousekeepingTaskRepository {

    void save(HouseKeepingTask t);

    Optional<HouseKeepingTask> findById(String id);

    List<HouseKeepingTask> findAll();

    void delete(String id);
}
