package state;

import model.Booking;

public final class PendingState implements BookingState {

    public String name() {
        return "PENDING";
    }

    public void pay(Booking b) {
        b.transition(new ConfirmedState());
    }

    public void cancel(Booking b) {
        b.transition(new CancelledState());
    }
    public void validatePayment() {}
    public void validateCancellation() {}
    public boolean canRemoveUnpaid() { return true; }
}
