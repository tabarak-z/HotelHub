package model;

import error.InvalidStateTransitionException;
import java.time.LocalDate;

public final class ConfirmedState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.CONFIRMED; }
    @Override public void checkIn(Booking booking, LocalDate today) {
        if (!today.equals(booking.getDates().checkIn()))
            throw new InvalidStateTransitionException("check-in is allowed only on " + booking.getDates().checkIn());
        booking.transitionTo(new CheckedInState());
    }
    @Override public void cancel(Booking booking) { booking.transitionTo(new CancelledState()); }
    @Override public void markNoShow(Booking booking, LocalDate today) {
        if (today.isBefore(booking.getDates().checkIn()))
            throw new InvalidStateTransitionException("NO_SHOW is allowed on or after the check-in date");
        booking.transitionTo(new NoShowState());
    }
}
