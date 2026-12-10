package state;

public final class CancelledState implements BookingState {

    public String name() {

        return "CANCELLED";
    }
    public boolean blocksOverlap() {
        return false; }
}
