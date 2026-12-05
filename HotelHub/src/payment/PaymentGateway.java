package payment;
import model.Money;
public interface PaymentGateway{String provider();
    String charge(Money amount,String reference);
    void refund(String transactionId,Money amount);
}
