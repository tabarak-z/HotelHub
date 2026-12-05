package payment;
import model.*;
import java.util.*;
import error.PaymentDeclinedException;
public final class PaymentService{
    private final Map<String,PaymentGateway> gateways;
    private String active;
    public PaymentService(Collection<PaymentGateway> g,String initial){
        Map<String,PaymentGateway> m=new HashMap<>();
        g.forEach(x->m.put(x.provider(),x));
        gateways=Map.copyOf(m);
        if(!gateways.containsKey(initial))throw new IllegalArgumentException("Unknown provider");
        active=initial;}
    public void use(String p){
        if(!gateways.containsKey(p))throw new IllegalArgumentException("Unknown provider: "+p);
        active=p;}
    public String activeProvider(){
        return active;}
    public String pay(Money m,String ref){
        return gateway().charge(m,ref);}
    public void refund(String provider,String txn,Money m){
        PaymentGateway g=gateways.get(provider);
        if(g==null)throw new PaymentDeclinedException("Original provider unavailable");
        g.refund(txn,m);}
    private PaymentGateway gateway(){
        return gateways.get(active);}}
