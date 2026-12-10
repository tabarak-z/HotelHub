package pricing;

import model.Money;

public final class AirportPickupDecorator extends PriceCalculatorDecorator {

    private final long nights;

    public AirportPickupDecorator(PriceCalculator w, long n) {
        super(w);
        nights = n;
    }

    public Money calculate() {
        return super.calculate().add(new Money(new java.math.BigDecimal("20")));
    }
}
