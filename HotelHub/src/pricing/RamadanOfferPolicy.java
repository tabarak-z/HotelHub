package pricing;

import model.DateRange;
import model.MembershipLevel;
import java.math.BigDecimal;

public final class RamadanOfferPolicy implements PricingPolicy {
    @Override public String name() { return "RAMADAN"; }
    @Override public BigDecimal apply(BigDecimal subtotal, DateRange dates, MembershipLevel membership) {
        return subtotal.multiply(new BigDecimal("0.85"));
    }
}