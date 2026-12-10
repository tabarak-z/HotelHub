package room;

import java.math.BigDecimal;

public final class Suite extends Room {

    public Suite(int n, RoomStatus s) {

        super(n, s);
    }

    public BigDecimal nightlyRate() {

        return new BigDecimal("150");
    }

    public String type() {

        return "SUITE";
    }

    public BigDecimal includedNightlyCharge() {

        return new BigDecimal("30");
    }

    public BigDecimal includedBookingCharge() {

        return new BigDecimal("25");
    }
}