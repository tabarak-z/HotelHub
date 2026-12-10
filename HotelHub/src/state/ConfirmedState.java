package state;

import model.Booking;

public final class ConfirmedState implements BookingState {

    public String name() {
        return "CONFIRMED";
    }

    public void checkIn(Booking b) {
        b.transition(new CheckedInState());
    }

    public void cancel(Booking b) {
        b.transition(new CancelledState());
    }

    public void noShow(Booking b) {
        b.transition(new NoShowState());
    }
    public void validateCancellation() {}

    public boolean requiresRefund() {
        return true; }

    public boolean countsInReport() {
        return true; }
}
