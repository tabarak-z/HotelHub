package room;

import java.math.BigDecimal;

public abstract class Room {

    private final int number;
    private RoomStatus status;

    protected Room(int n, RoomStatus s) {
        number = n;
        status = s;
    }

    public int number() {

        return number;
    }

    public RoomStatus status() {

        return status;
    }

    public void setStatus(RoomStatus s) {

        status = s;
    }

    public abstract BigDecimal nightlyRate();

    public abstract String type();

    public BigDecimal includedNightlyCharge() {
        return BigDecimal.ZERO;
    }

    public BigDecimal includedBookingCharge() {
        return BigDecimal.ZERO;
    }
}
