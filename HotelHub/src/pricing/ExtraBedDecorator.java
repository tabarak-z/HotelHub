package pricing;

import model.Money;

public final class ExtraBedDecorator extends PriceCalculatorDecorator {

    private final long nights;

    public ExtraBedDecorator(PriceCalculator w, long n) {
        super(w);
        nights = n;
    }

    public Money calculate() {
        return super.calculate().add(new Money(new java.math.BigDecimal("15").multiply(java.math.BigDecimal.valueOf(nights))));
    }
}
