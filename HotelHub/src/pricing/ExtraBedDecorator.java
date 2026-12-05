package pricing;

import model.DateRange;
import room.Room;
import java.math.BigDecimal;

public final class ExtraBedDecorator extends PriceCalculatorDecorator {
    public ExtraBedDecorator(PriceCalculator delegate) { super(delegate); }
    @Override public BigDecimal calculate(Room room, DateRange dates) {
        return delegate.calculate(room, dates).add(new BigDecimal("15.00").multiply(BigDecimal.valueOf(dates.nights())));
    }
}
