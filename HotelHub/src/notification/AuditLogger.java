package notification;
import java.time.*;
public final class AuditLogger implements BookingListener{
    public void onBookingEvent(BookingEvent e){
        System.out.println("[AUDIT "+Instant.now()+"] "+e.booking().id()+" -> "+e.action());}}
