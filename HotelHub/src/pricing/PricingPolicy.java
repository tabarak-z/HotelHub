package pricing;

import model.*;
import java.time.LocalDate;

public interface PricingPolicy {

    Money apply(Money subtotal, Guest guest, LocalDate checkIn, long nights);
}
