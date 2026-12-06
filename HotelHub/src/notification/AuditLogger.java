package notification;

import java.time.Clock;
import java.time.Instant;

public final class AuditLogger implements BookingListener {
    private final Clock clock;
    public AuditLogger(Clock clock) { this.clock = clock; }
    public void onBookingEvent(BookingEvent e) {
        System.out.println("[AUDIT " + Instant.now(clock) + "] " + e.booking().id() + " -> " + e.action());
    }
    public void logCommand(String action) {
        System.out.println("[AUDIT " + Instant.now(clock) + "] " + action);
    }
}
