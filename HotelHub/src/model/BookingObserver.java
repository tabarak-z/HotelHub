package model;

public interface BookingObserver {
    void onBookingEvent(BookingEvent event);
}