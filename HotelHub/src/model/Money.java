package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {
    private final BigDecimal amount;
    private Money(BigDecimal amount) { this.amount = amount.setScale(2, RoundingMode.HALF_UP); }
    public static Money of(BigDecimal amount) { return new Money(Objects.requireNonNull(amount)); }
    public static Money of(String amount) { return of(new BigDecimal(amount)); }
    public static Money zero() { return of(BigDecimal.ZERO); }
    public BigDecimal amount() { return amount; }
    public Money add(Money other) { return of(amount.add(other.amount)); }
    public Money subtract(Money other) { return of(amount.subtract(other.amount)); }
    public boolean isPositive() { return amount.signum() > 0; }
    @Override public int compareTo(Money other) { return amount.compareTo(other.amount); }
    @Override public String toString() { return amount.toPlainString(); }
    @Override public boolean equals(Object other) { return other != null && other.getClass() == Money.class && amount.compareTo(((Money) other).amount) == 0; }
    @Override public int hashCode() { return amount.stripTrailingZeros().hashCode(); }
}
