package error;
public class HotelException extends RuntimeException {
    public HotelException(String m){
        super(m);}
    public HotelException(String m,Throwable c){
        super(m,c);} }
