package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BookingEventPublisher {
    private final List<BookingObserver> observers = new ArrayList<>();
    public void subscribe(BookingObserver observer) { observers.add(Objects.requireNonNull(observer)); }
    public void publish(BookingEvent event) {
        for (BookingObserver observer : List.copyOf(observers)) observer.onBookingEvent(event);
    }
}