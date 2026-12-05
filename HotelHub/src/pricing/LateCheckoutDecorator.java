package pricing;

import model.DateRange;
import room.Room;
import java.math.BigDecimal;

public final class LateCheckoutDecorator extends PriceCalculatorDecorator {
    public LateCheckoutDecorator(PriceCalculator delegate) { super(delegate); }
    @Override public BigDecimal calculate(Room room, DateRange dates) {
        return delegate.calculate(room, dates).add(new BigDecimal("25.00"));
    }
}
