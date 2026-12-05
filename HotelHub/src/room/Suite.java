package room;

import java.math.BigDecimal;

public final class SuiteRoom extends Room {
    public SuiteRoom(int number, RoomStatus status) { super(number, status); }
    @Override public String getType() { return "SUITE"; }

    @Override public BigDecimal getNightlyRate() { return new BigDecimal("180.00"); }


    @Override public BigDecimal getOneTimeCharge() { return new BigDecimal("25.00"); }
}
