package notification;
public final class SmsNotifier implements BookingListener{
    public void onBookingEvent(BookingEvent e){
        e.booking().guest().phone().ifPresent(p->System.out.println("[SMS to "+p+"] "+e.action()+" booking "+e.booking().id()));}}
