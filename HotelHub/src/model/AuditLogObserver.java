package model;

import java.util.ArrayList;
import java.util.List;

public final class AuditLogObserver implements BookingObserver {
    private final List<String> entries = new ArrayList<>();
    @Override public void onBookingEvent(BookingEvent event) {
        record(event.occurredAt() + " BOOKING " + event.booking().getId() + " " + event.type() + " -> " + event.booking().getStatus());
    }
    public void recordCommandAction(String action) { record("COMMAND " + action); }
    private void record(String entry) {
        entries.add(entry);
        System.out.println("[AUDIT] " + entry);
    }
    public List<String> entries() { return List.copyOf(entries); }
}
