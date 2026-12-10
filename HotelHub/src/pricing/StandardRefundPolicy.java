package pricing;

import model.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

public final class StandardRefundPolicy implements RefundPolicy {

    public Money refund(Booking b, LocalDate today) {
        if (b.guest().membership() == Guest.Membership.GOLD)
            return b.total();

        long days = ChronoUnit.DAYS.between(today, b.dates().checkIn());

        if (days >= 7)
            return b.total();

        if (days >= 2)
            return new Money(b.total().amount().multiply(new BigDecimal("0.50")).setScale(2, java.math.RoundingMode.HALF_UP));

        return Money.of("0.00");
    }
}
