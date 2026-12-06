package model;
import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
import state.*;
public final class Booking {
    private final String id;
    private final Guest guest;
    private final int roomNumber;
    private final DateRange dates;
    private final boolean extraBed,airportPickup,lateCheckout;
    private final String specialRequests;
    private final Money total;
    private BookingState state;
    private String paymentProvider,transactionId;
    private Money refunded=Money.of("0.00");
    private Booking(Builder b){
        id=b.id;
        guest=b.guest;
        roomNumber=b.room;
        dates=new DateRange(b.in,b.out);
        extraBed=b.extraBed;
        airportPickup=b.airportPickup;
        lateCheckout=b.lateCheckout;
        specialRequests=b.requests;
        total=b.total;
        state=new PendingState();}
    public static Builder builder(){
        return new Builder();}
    public String id(){
        return id;}
    public Guest guest(){
        return guest;}
    public int roomNumber(){
        return roomNumber;}
    public DateRange dates(){
        return dates;}
    public long nights(){
        return dates.nights();}
    public boolean extraBed(){
        return extraBed;}
    public boolean airportPickup(){
        return airportPickup;}
    public boolean lateCheckout(){
        return lateCheckout;}
    public String specialRequests(){
        return specialRequests;}
    public Money total(){
        return total;}
    public BookingState state(){
        return state;
    }
    public String status(){
        return state.name();
    }
    public void transition(BookingState s){
        state=Objects.requireNonNull(s);}
    public void payment(String provider,String txn){
        paymentProvider=provider;transactionId=txn;}
    public String paymentProvider()
    {return paymentProvider;}
    public String transactionId()
    {return transactionId;}
    public Money refunded(){
        return refunded;}
    public void addRefund(Money m){
        refunded=refunded.add(m);}
    public boolean hasPaidRefund(){
        return refunded.amount().compareTo(BigDecimal.ZERO)>0;}
    public static final class Builder {
        private String id,requests="";
        private Guest guest;
        private int room;
        private LocalDate in,out;
        private boolean extraBed,airportPickup,lateCheckout;
        private Money total;
        public Builder id(String x){
            id=x;return this;}
        public Builder guest(Guest x){
            guest=x;return this;}
        public Builder roomNumber(int x){
            room=x;
            return this;
        }
        public Builder dates(LocalDate a,LocalDate b){
            in=a;out=b;return this;}
        public Builder extraBed(boolean x)
        {extraBed=x;
            return this;
        }
        public Builder airportPickup(boolean x){
            airportPickup=x;
            return this;} public Builder lateCheckout(boolean x){
            lateCheckout=x;
            return this;}
        public Builder specialRequests(String x){
            requests=x==null?"":x;
            return this;}
        public Builder total(Money x)
        {total=x;
            return this;}
        public Booking build(){
            if(id==null||id.isBlank()||guest==null||room<=0||in==null||out==null||total==null)throw new error.InvalidBookingException("Missing required booking fields");
            if(total.amount().signum()<0) throw new error.InvalidBookingException("Negative booking total");
            new DateRange(in,out);
            return new Booking(this);} }
}
