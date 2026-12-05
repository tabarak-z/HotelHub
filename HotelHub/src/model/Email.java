package model;
import error.InvalidEmailException;
import java.util.regex.Pattern;
public final class Email {
    private static final Pattern P=Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private final String value;
    public Email(String v){if(v==null||!P.matcher(v.trim()).matches())throw new InvalidEmailException("Invalid email: "+v);value=v.trim();}
    public String value(){return value;} public String toString(){return value;} }
