package model;
import java.math.*;
import java.util.Objects;
public final class Money {
    public static final RoundingMode ROUNDING=RoundingMode.HALF_UP;
    private final BigDecimal amount;
    public Money(BigDecimal a){Objects.requireNonNull(a);
        amount=a;}
    public Money(String a){
        this(new BigDecimal(a));}
    public static Money of(String a){
        return new Money(a);}
    public BigDecimal amount(){
        return amount;}
    public Money add(Money x){
        return new Money(amount.add(x.amount));}
    public Money multiply(BigDecimal x){
        return new Money(amount.multiply(x));
    }
    public Money percent(BigDecimal x){
        return multiply(x);}
    public boolean isPositive(){
        return amount.signum()>0;}
    public String toString(){
        return amount.setScale(2,ROUNDING).toPlainString();} }
