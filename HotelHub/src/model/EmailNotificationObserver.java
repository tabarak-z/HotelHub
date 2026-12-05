package model;

public final class EmailNotificationObserver implements BookingObserver {
    private int sentCount;
    @Override public void onBookingEvent(BookingEvent event) {
        sentCount++;
        System.out.println("[EMAIL] To " + event.booking().getGuest().email() + ": booking " +
                event.booking().getId() + " is now " + event.booking().getStatus());
    }
    public int sentCount() { return sentCount; }
}
