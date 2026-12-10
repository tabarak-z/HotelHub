package pricing;

import model.*;
import java.math.BigDecimal;
import java.time.*;

public final class StandardPricingPolicy implements PricingPolicy {

    public Money apply(Money m, Guest g, LocalDate d, long n) {
        BigDecimal v = m.amount();

        if (d.getMonth() == Month.JULY || d.getMonth() == Month.AUGUST)
            v = v.multiply(new BigDecimal("1.20"));

        if (n >= 7)
            v = v.multiply(new BigDecimal("0.90"));

        if (g.membership() == Guest.Membership.SILVER)
            v = v.multiply(new BigDecimal("0.95"));

        if (g.membership() == Guest.Membership.GOLD)
            v = v.multiply(new BigDecimal("0.90"));

        return new Money(v.multiply(new BigDecimal("1.16")).setScale(2, java.math.RoundingMode.HALF_UP));
    }
}
