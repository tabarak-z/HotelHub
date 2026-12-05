package payment;
import com.thirdparty.GlobalPayGateway;
import model.Money;
import error.PaymentDeclinedException;
public final class GlobalPayAdapter implements PaymentGateway{
    private final GlobalPayGateway client;
    private final String token;
    public GlobalPayAdapter(GlobalPayGateway c,String t){
        client=c;token=t;}
    public String provider(){
        return "GLOBALPAY";}
    public String charge(Money m,String ref){
        try{return client.charge(token,m.amount(),"USD",ref);}
        catch(GlobalPayGateway.GlobalPayException e){
            throw new PaymentDeclinedException(e.getMessage());
        }}
    public void refund(String id,Money m){try{client.refund(token,id,m.amount());}
    catch(GlobalPayGateway.GlobalPayException e){
        throw new PaymentDeclinedException(e.getMessage());}}}
