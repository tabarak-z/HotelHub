package room;

import error.RoomNotAvailableException;
import java.math.BigDecimal;
import java.util.Objects;

public abstract class Room {
    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        if (number <= 0) throw new IllegalArgumentException("Room number must be positive");
        this.number = number;
        this.status = Objects.requireNonNull(status);
    }

    public final int getNumber() { return number; }
    public final RoomStatus getStatus() { return status; }
    public abstract String getType();
    public abstract BigDecimal getNightlyRate();
    public abstract BigDecimal getOneTimeCharge();

    public final boolean isBookable() { return status != RoomStatus.MAINTENANCE; }

    public final void occupy() {
        if (status != RoomStatus.AVAILABLE)
            throw new RoomNotAvailableException(number + " is " + status + " and cannot be checked into");
        status = RoomStatus.OCCUPIED;
    }

    public final void markDirty() { status = RoomStatus.DIRTY; }
    public final void markAvailable() { status = RoomStatus.AVAILABLE; }
    public final void restoreStatus(RoomStatus newStatus) { status = Objects.requireNonNull(newStatus); }

    @Override public String toString() { return getType() + " room " + number + " (" + status + ")"; }
}
