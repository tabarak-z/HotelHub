package pricing;

import model.*;
import room.Room;
import java.math.BigDecimal;

public final class BasePriceCalculator implements PriceCalculator {

    private final Room room;
    private final long nights;

    public BasePriceCalculator(Room r, long n) {
        room = r;
        nights = n;
    }

    public Money calculate() {
        BigDecimal nightly = room.nightlyRate().add(room.includedNightlyCharge());
        BigDecimal v = nightly.multiply(BigDecimal.valueOf(nights)).add(room.includedBookingCharge());
        return new Money(v);
    }
}
