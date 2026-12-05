package pricing;

import model.DateRange;
import model.MembershipLevel;
import java.math.BigDecimal;
import java.util.Map;

public final class StandardPricingPolicy implements PricingPolicy {
    private static final Map<MembershipLevel, BigDecimal> MEMBERSHIP_FACTORS = Map.of(
            MembershipLevel.REGULAR, BigDecimal.ONE,
            MembershipLevel.SILVER, new BigDecimal("0.95"),
            MembershipLevel.GOLD, new BigDecimal("0.90"));

    @Override public String name() { return "STANDARD"; }

    @Override public BigDecimal apply(BigDecimal subtotal, DateRange dates, MembershipLevel membership) {
        BigDecimal amount = subtotal;
        int month = dates.checkIn().getMonthValue();
        if (month == 7 || month == 8) amount = amount.multiply(new BigDecimal("1.20"));
        if (dates.nights() >= 7) amount = amount.multiply(new BigDecimal("0.90"));
        return amount.multiply(MEMBERSHIP_FACTORS.get(membership));
    }
}