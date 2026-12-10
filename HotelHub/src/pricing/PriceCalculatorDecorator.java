package pricing;

import model.Money;

public abstract class PriceCalculatorDecorator implements PriceCalculator {

    protected final PriceCalculator wrapped;

    protected PriceCalculatorDecorator(PriceCalculator w) {
        wrapped = w;
    }

    public Money calculate() {
        return wrapped.calculate();
    }
}
