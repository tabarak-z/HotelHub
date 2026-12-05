package room;

import java.math.BigDecimal;

public final class SingleRoom extends Room {
    public SingleRoom(int number, RoomStatus status) { super(number, status); }
    @Override public String getType() { return "SINGLE"; }
    @Override public BigDecimal getNightlyRate() { return new BigDecimal("50.00"); }
    @Override public BigDecimal getOneTimeCharge() { return BigDecimal.ZERO; }
}
