package model;

import error.RoomNotFoundException;
import room.RoomRepository;
import java.util.List;
import java.util.Objects;

public final class HousekeepingService {
    private final HousekeepingTaskRepository tasks;
    private final RoomRepository rooms;
    public HousekeepingService(HousekeepingTaskRepository tasks, RoomRepository rooms) {
        this.tasks = Objects.requireNonNull(tasks);
        this.rooms = Objects.requireNonNull(rooms);
    }
    public List<HousekeepingTask> listTasks() { return tasks.findAll(); }
    public void markClean(String taskId) {
        HousekeepingTask task = tasks.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        rooms.findByNumber(task.room().getNumber()).orElseThrow(() -> new RoomNotFoundException(String.valueOf(task.room().getNumber()))).markAvailable();
        task.complete();
    }
}