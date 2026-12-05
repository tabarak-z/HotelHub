package pricing;

import model.Booking;
import model.Money;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

public final class StandardRefundPolicy implements RefundPolicy {
    @Override public Money calculate(Booking booking, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, booking.getDates().checkIn());
        BigDecimal factor = days >= 7 ? BigDecimal.ONE : (days >= 2 ? new BigDecimal("0.50") : BigDecimal.ZERO);
        return Money.of(booking.getTotalPrice().amount().multiply(factor));
    }
}