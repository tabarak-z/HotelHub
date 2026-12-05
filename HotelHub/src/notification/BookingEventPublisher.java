package notification;
import java.util.*;
public final class BookingEventPublisher{private final List<BookingListener> listeners=new ArrayList<>();
    public void subscribe(BookingListener l)
    {listeners.add(l);
    }
    public void publish(BookingEvent e)
    {List.copyOf(listeners).forEach(l->l.onBookingEvent(e));
    }}
