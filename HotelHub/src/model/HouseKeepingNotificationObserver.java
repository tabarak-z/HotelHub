package model;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

public final class HousekeepingNotificationObserver implements BookingObserver {
    private final HousekeepingTaskRepository tasks;
    private final Clock clock;
    public HousekeepingNotificationObserver(HousekeepingTaskRepository tasks, Clock clock) {
        this.tasks = Objects.requireNonNull(tasks);
        this.clock = Objects.requireNonNull(clock);
    }
    @Override public void onBookingEvent(BookingEvent event) {
        if (event.type() == BookingEventType.CHECKED_OUT) {
            tasks.save(new HousekeepingTask(event.booking(), LocalDateTime.now(clock)));
            System.out.println("[HOUSEKEEPING] Cleaning task created for room " + event.booking().getRoom().getNumber());
        } else if (event.type() == BookingEventType.CHECK_OUT_UNDONE) {
            tasks.deleteByBookingId(event.booking().getId());
            System.out.println("[HOUSEKEEPING] Cleaning task removed after undo");
        }
    }
}