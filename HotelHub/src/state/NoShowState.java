package state;

public final class NoShowState implements BookingState {

    public String name() {
        return "NO_SHOW";
    }
    public boolean blocksOverlap() { return false; }
}
