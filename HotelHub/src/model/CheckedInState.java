package model;

public final class CheckedInState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.CHECKED_IN; }
    @Override public void checkOut(Booking booking) { booking.transitionTo(new CheckedOutState()); }
}
