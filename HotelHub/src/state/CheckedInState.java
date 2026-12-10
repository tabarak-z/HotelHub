package state;

import model.Booking;

public final class CheckedInState implements BookingState {

    public String name() {
        return "CHECKED_IN";
    }

    public void checkOut(Booking b) {
        b.transition(new CheckedOutState());
    }
    public boolean countsInReport() {
        return true; }
}
