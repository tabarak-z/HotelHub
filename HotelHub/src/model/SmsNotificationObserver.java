package model;

public final class SmsNotificationObserver implements BookingObserver {
    private int sentCount;
    @Override public void onBookingEvent(BookingEvent event) {
        event.booking().getGuest().phoneNumber().ifPresent(phone -> {
            sentCount++;
            System.out.println("[SMS] To " + phone + ": booking " + event.booking().getId() +
                    " is now " + event.booking().getStatus());
        });
    }
    public int sentCount() { return sentCount; }
}