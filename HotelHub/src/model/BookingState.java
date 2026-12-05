package model;

import java.time.LocalDate;
import java.util.function.Supplier;
import payment.PaymentTransaction;

public interface BookingState {
    BookingStatus status();
    void pay(Booking booking, Supplier<PaymentTransaction> paymentAction);
    void checkIn(Booking booking, LocalDate today);
    void checkOut(Booking booking);
    void cancel(Booking booking);
    void markNoShow(Booking booking, LocalDate today);
}
