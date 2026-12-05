package notification;
public final class EmailNotifier implements BookingListener{
    public void onBookingEvent(BookingEvent e){
        System.out.println("[EMAIL to "+e.booking().guest().email()+"] "+e.action()+" booking "+e.booking().id());
    }}
