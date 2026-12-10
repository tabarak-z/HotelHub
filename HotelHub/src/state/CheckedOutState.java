package state;

public final class CheckedOutState implements BookingState {

    public String name() {
        return "CHECKED_OUT";
    }
    public boolean countsInReport() {
        return true; }
}
