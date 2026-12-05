package model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
public final class DateRange {
    private final LocalDate checkIn,checkOut;
    public DateRange(LocalDate in,LocalDate out){
        Objects.requireNonNull(in);
        Objects.requireNonNull(out);
        if(!out.isAfter(in))throw new IllegalArgumentException("Check-out must be after check-in");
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
