package payment;

import com.thirdparty.PayFastClient;
import model.Money;
import error.PaymentDeclinedException;

public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client;
    private final String key;
    public PayFastAdapter(PayFastClient c, String k) { client = c; key = k; }
    public String provider() { return "PAYFAST"; }
    private long cents(Money m) {
        try { return m.amount().movePointRight(2).longValueExact(); }
        catch (ArithmeticException e) { throw new PaymentDeclinedException("Invalid payment amount"); }
    }
    public String charge(Money m, String ref) {
        int code = client.makeTxn(key, cents(m), "USD");
        if (code == 451) throw new PaymentDeclinedException("PayFast declined: amount exceeds transaction limit");
        if (code != 0) throw new PaymentDeclinedException("PayFast declined: invalid payment amount");
        return "PF-" + ref;
    }
    public void refund(String id, Money m) {
        int code = client.reverseTxn(key, cents(m));
        if (code != 0) throw new PaymentDeclinedException("PayFast rejected the refund");
    }
}
