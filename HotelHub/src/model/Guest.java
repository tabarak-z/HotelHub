package model;
import java.util.Optional;
public final class Guest {
    public enum Membership { REGULAR,SILVER,GOLD }
    private final String id,name;
    private final Email email;
    private final String phone;
    private final Membership membership;
    public Guest(String id,String name,String email,String phone,Membership membership){
        if(id==null||id.isBlank()||name==null||name.isBlank())
            throw new error.InvalidBookingException("Guest id and name required");
        this.id=id;this.name=name;this.email=new Email(email);
        this.phone=phone==null||phone.isBlank()?null:phone;
        this.membership=membership==null?Membership.REGULAR:membership;}
    public String id(){
        return id;}
    public String name(){
        return name;}
    public Email email(){
        return email;}
    public Optional<String> phone(){
        return Optional.ofNullable(phone);}
    public Membership membership(){
        return membership;} }
