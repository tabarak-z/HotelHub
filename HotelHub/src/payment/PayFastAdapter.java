package payment;
import com.thirdparty.PayFastClient;
import model.Money;
import error.PaymentDeclinedException;
public final class PayFastAdapter implements PaymentGateway{
    private final PayFastClient client;
    private final String key;
    public PayFastAdapter(PayFastClient c,String k){
        client=c;key=k;}
    public String provider(){
        return "PAYFAST";}
    public String charge(Money m,String ref){
        long cents=m.amount().movePointRight(2).longValueExact();
        int code=client.makeTxn(key,cents,"USD");if(code!=0)
            throw new PaymentDeclinedException("PayFast declined payment (code "+code+")");
        return "PF-"+ref;}
    public void refund(String id,Money m){
        int code=client.reverseTxn(key,m.amount().movePointRight(2).longValueExact());
        if(code!=0)throw new PaymentDeclinedException("PayFast refund rejected (code "+code+")");}}
