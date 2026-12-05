package payment;

import model.Money;

public interface PaymentGateway {
    PaymentReceipt charge(Money amount, String reference);
    void refund(PaymentReceipt receipt, Money amount);
    String providerName();
}