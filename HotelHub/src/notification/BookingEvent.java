package notification;
import model.Booking;
public record BookingEvent(Booking booking,String action){}
