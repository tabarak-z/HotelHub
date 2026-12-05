package model;

import room.Room;
import java.time.LocalDateTime;
import java.util.Objects;

public final class HousekeepingTask {
    private final String id;
    private final Booking booking;
    private final Room room;
    private final LocalDateTime createdAt;
    private boolean completed;

    public HousekeepingTask(Booking booking, LocalDateTime createdAt) {
        this.id = java.util.UUID.randomUUID().toString();
        this.booking = Objects.requireNonNull(booking);
        this.room = booking.getRoom();
        this.createdAt = Objects.requireNonNull(createdAt);
    }
    public String id() { return id; }
    public Booking booking() { return booking; }
    public Room room() { return room; }
    public LocalDateTime createdAt() { return createdAt; }
    public boolean completed() { return completed; }
    public void complete() { completed = true; }
    @Override public String toString() {
        return "Task " + id + " | room " + room.getNumber() + " | booking " + booking.getId() + " | completed=" + completed;
    }
}