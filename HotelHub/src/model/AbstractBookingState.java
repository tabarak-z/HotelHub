package model;

import error.InvalidStateTransitionException;
import java.time.LocalDate;
import java.util.function.Supplier;
import payment.PaymentTransaction;

abstract class AbstractBookingState implements BookingState {
    protected InvalidStateTransitionException invalid(String action) {
        return new InvalidStateTransitionException("cannot " + action + " while booking is " + status());
    }
    @Override public void pay(Booking booking, Supplier<PaymentTransaction> paymentAction) { throw invalid("pay"); }
    @Override public void checkIn(Booking booking, LocalDate today) { throw invalid("check in"); }
    @Override public void checkOut(Booking booking) { throw invalid("check out"); }
    @Override public void cancel(Booking booking) { throw invalid("cancel"); }
    @Override public void markNoShow(Booking booking, LocalDate today) { throw invalid("mark no-show"); }
}