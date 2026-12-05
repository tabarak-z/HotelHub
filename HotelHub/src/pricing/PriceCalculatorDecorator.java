package pricing;

import model.DateRange;
import room.Room;
import java.math.BigDecimal;
import java.util.Objects;

public abstract class PriceCalculatorDecorator implements PriceCalculator {
    protected final PriceCalculator delegate;
    protected PriceCalculatorDecorator(PriceCalculator delegate) { this.delegate = Objects.requireNonNull(delegate); }
    @Override public abstract BigDecimal calculate(Room room, DateRange dates);
}
