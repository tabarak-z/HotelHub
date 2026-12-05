package pricing;

import model.DateRange;
import room.Room;
import java.math.BigDecimal;

public final class AirportPickupDecorator extends PriceCalculatorDecorator {
    public AirportPickupDecorator(PriceCalculator delegate) { super(delegate); }
    @Override public BigDecimal calculate(Room room, DateRange dates) {
        return delegate.calculate(room, dates).add(new BigDecimal("20.00"));
    }
}