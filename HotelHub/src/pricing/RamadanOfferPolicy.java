package pricing;

import model.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class RamadanOfferPolicy implements PricingPolicy {

    public Money apply(Money m, Guest g, LocalDate d, long n) {
        return new Money(m.amount().multiply(new BigDecimal("0.85")).multiply(new BigDecimal("1.16")).setScale(2, java.math.RoundingMode.HALF_UP));
    }
}
