package model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import error.InvalidBookingException;
public final class DateRange {
    private final LocalDate checkIn,checkOut;
    public DateRange(LocalDate in,LocalDate out){
        if (in == null || out == null) throw new InvalidBookingException("Booking dates required");
        if(!out.isAfter(in))throw new InvalidBookingException("Check-out must be after check-in");
        checkIn=in;
        checkOut=out;
    }
    public LocalDate checkIn()
    {return checkIn;}
    public LocalDate checkOut(){
        return checkOut;}
    public long nights(){
        return ChronoUnit.DAYS.between(checkIn,checkOut);}
    public boolean overlaps(DateRange o)
    {return checkIn.isBefore(o.checkOut)&&o.checkIn.isBefore(checkOut);} }
