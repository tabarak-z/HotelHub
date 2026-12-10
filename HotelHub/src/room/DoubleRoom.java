package room;

import java.math.BigDecimal;

public final class DoubleRoom extends Room {

    public DoubleRoom(int n, RoomStatus s) {

        super(n, s);
    }

    public BigDecimal nightlyRate() {
        return new BigDecimal("80");
    }

    public String type() {
        return "DOUBLE";
    }

    public BigDecimal includedNightlyCharge() {
        return new BigDecimal("10");
    }
}
