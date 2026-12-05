package room;

import java.math.BigDecimal;

public final class DoubleRoom extends Room {
    public DoubleRoom(int number, RoomStatus status) { super(number, status); }
    @Override public String getType() { return "DOUBLE"; }
    // 80.00 room charge + 10.00 breakfast for two, per night.
    @Override public BigDecimal getNightlyRate() { return new BigDecimal("90.00"); }
    @Override public BigDecimal getOneTimeCharge() { return BigDecimal.ZERO; }
}
