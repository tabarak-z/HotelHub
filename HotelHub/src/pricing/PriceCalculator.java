package pricing;

import model.DateRange;
import room.Room;
import java.math.BigDecimal;

public interface PriceCalculator {
    BigDecimal calculate(Room room, DateRange dates);
}