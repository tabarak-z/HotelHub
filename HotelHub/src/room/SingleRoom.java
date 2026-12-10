package room;

import java.math.BigDecimal;

public final class SingleRoom extends Room {

    public SingleRoom(int n, RoomStatus s) {

        super(n, s);
    }

    public BigDecimal nightlyRate() {

        return new BigDecimal("50");
    }

    public String type() {
        return "SINGLE";
    }
}
