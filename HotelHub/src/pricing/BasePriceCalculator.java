package pricing;

import model.DateRange;
import room.Room;
import java.math.BigDecimal;

public final class BasePriceCalculator implements PriceCalculator {
    @Override public BigDecimal calculate(Room room, DateRange dates) {
        return room.getNightlyRate().multiply(BigDecimal.valueOf(dates.nights()))
                .add(room.getOneTimeCharge());
    }
}
