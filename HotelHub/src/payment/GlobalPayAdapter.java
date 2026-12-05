package payment;

import com.thirdparty.GlobalPayGateway;
import error.PaymentDeclinedException;
import model.Money;

public final class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway gateway;
    private final String apiToken;
    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken) {
        this.gateway = gateway;
        this.apiToken = apiToken;
    }
    @Override public PaymentReceipt charge(Money amount, String reference) {
        try {
            String transactionId = gateway.charge(apiToken, amount.amount(), "USD", reference);
            return new PaymentReceipt(providerName(), transactionId);
        } catch (GlobalPayGateway.GlobalPayException ex) {
            throw new PaymentDeclinedException(ex.getMessage(), ex);
        }
    }
    @Override public void refund(PaymentReceipt receipt, Money amount) {
        try { gateway.refund(apiToken, receipt.transactionId(), amount.amount()); }
        catch (GlobalPayGateway.GlobalPayException ex) {
            throw new PaymentDeclinedException(ex.getMessage(), ex);
        }
    }
    @Override public String providerName() { return "GLOBALPAY"; }
}