package pricing;

import model.BookingExtra;
import model.DateRange;
import model.MembershipLevel;
import model.Money;
import room.Room;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;

public final class PricingService {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.16");
    private final PriceCalculator baseCalculator;
    private final Map<BookingExtra, Function<PriceCalculator, PriceCalculator>> decorators;
    private final Map<String, PricingPolicy> policies;
    private PricingPolicy activePolicy;

    public PricingService(PriceCalculator baseCalculator, PricingPolicy standard, PricingPolicy ramadan) {
        this.baseCalculator = Objects.requireNonNull(baseCalculator);
        this.decorators = Map.of(
                BookingExtra.EXTRA_BED, ExtraBedDecorator::new,
                BookingExtra.AIRPORT_PICKUP, AirportPickupDecorator::new,
                BookingExtra.LATE_CHECKOUT, LateCheckoutDecorator::new);
        Map<String, PricingPolicy> registered = new HashMap<>();
        registered.put(standard.name(), standard);
        registered.put(ramadan.name(), ramadan);
        this.policies = Map.copyOf(registered);
        this.activePolicy = standard;
    }

    public Money calculate(Room room, DateRange dates, Set<BookingExtra> extras, MembershipLevel membership) {
        PriceCalculator calculator = baseCalculator;
        for (BookingExtra extra : extras) calculator = decorators.get(extra).apply(calculator);
        BigDecimal subtotal = calculator.calculate(room, dates);
        BigDecimal afterPolicy = activePolicy.apply(subtotal, dates, membership);
        return Money.of(afterPolicy.multiply(VAT_FACTOR).setScale(2, RoundingMode.HALF_UP));
    }

    public void setPolicy(String policyName) {
        PricingPolicy selected = policies.get(policyName.trim().toUpperCase(Locale.ROOT));
        if (selected == null) throw new IllegalArgumentException("Unknown pricing policy: " + policyName);
        activePolicy = selected;
    }

    public String activePolicyName() { return activePolicy.name(); }
}