package payment;

import com.thirdparty.PayFastClient;
import error.PaymentDeclinedException;
import model.Money;
import java.util.UUID;

public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client;
    private final String merchantKey;
    public PayFastAdapter(PayFastClient client, String merchantKey) {
        this.client = client;
        this.merchantKey = merchantKey;
    }
    @Override public PaymentReceipt charge(Money amount, String reference) {
        long cents = amount.amount().movePointRight(2).longValueExact();
        int result = client.makeTxn(merchantKey, cents, "USD");
        if (result != 0) throw new PaymentDeclinedException("PayFast error code " + result);
        return new PaymentReceipt(providerName(), "PF-" + UUID.randomUUID());
    }
    @Override public void refund(PaymentReceipt receipt, Money amount) {
        long cents = amount.amount().movePointRight(2).longValueExact();
        int result = client.reverseTxn(merchantKey, cents);
        if (result != 0) throw new PaymentDeclinedException("PayFast refund error code " + result);
    }
    @Override public String providerName() { return "PAYFAST"; }
}
