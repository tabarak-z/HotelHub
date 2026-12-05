package pricing;

import model.DateRange;
import model.MembershipLevel;
import java.math.BigDecimal;

public interface PricingPolicy {
    String name();
    BigDecimal apply(BigDecimal subtotal, DateRange dates, MembershipLevel membership);
}