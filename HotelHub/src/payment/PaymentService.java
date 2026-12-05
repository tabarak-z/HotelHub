package payment;

import model.Money;
import error.RefundNotAllowedException;
import java.util.Map;
import java.util.Objects;

public final class PaymentService {
    private final Map<PaymentProvider, PaymentGateway> gateways;
    private PaymentProvider activeProvider;

    public PaymentService(Map<PaymentProvider, PaymentGateway> gateways, PaymentProvider initialProvider) {
        this.gateways = Map.copyOf(gateways);
        this.activeProvider = Objects.requireNonNull(initialProvider);
        if (!this.gateways.containsKey(initialProvider)) throw new IllegalArgumentException("Initial payment provider is not configured");
    }
    public void setActiveProvider(PaymentProvider provider) {
        if (!gateways.containsKey(provider)) throw new IllegalArgumentException("Payment provider is not configured: " + provider);
        activeProvider = provider;
    }
    public PaymentProvider activeProvider() { return activeProvider; }
    public PaymentTransaction charge(Money amount, String reference) {
        PaymentGateway gateway = gateways.get(activeProvider);
        PaymentReceipt receipt = gateway.charge(amount, reference);
        return new PaymentTransaction(gateway, receipt, amount);
    }
    public void refund(PaymentTransaction transaction, Money amount) {
        Money remaining = transaction.chargedAmount().subtract(transaction.refundedAmount());
        if (amount.compareTo(remaining) > 0)
            throw new RefundNotAllowedException("refund exceeds the remaining refundable amount");
        transaction.originalGateway().refund(transaction.receipt(), amount);
        transaction.addRefund(amount);
    }
}