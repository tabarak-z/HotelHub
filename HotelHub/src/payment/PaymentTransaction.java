package payment;

import model.Money;
import java.util.Objects;

public final class PaymentTransaction {
    private final PaymentGateway originalGateway;
    private final PaymentReceipt receipt;
    private final Money chargedAmount;
    private Money refundedAmount = Money.zero();

    public PaymentTransaction(PaymentGateway originalGateway, PaymentReceipt receipt, Money chargedAmount) {
        this.originalGateway = Objects.requireNonNull(originalGateway);
        this.receipt = Objects.requireNonNull(receipt);
        this.chargedAmount = Objects.requireNonNull(chargedAmount);
    }
    public PaymentGateway originalGateway() { return originalGateway; }
    public PaymentReceipt receipt() { return receipt; }
    public Money chargedAmount() { return chargedAmount; }
    public Money refundedAmount() { return refundedAmount; }
    public void addRefund(Money amount) { refundedAmount = refundedAmount.add(amount); }
}