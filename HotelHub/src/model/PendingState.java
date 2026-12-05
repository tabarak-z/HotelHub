package model;

import payment.PaymentTransaction;
import java.util.function.Supplier;

public final class PendingState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.PENDING; }
    @Override public void pay(Booking booking, Supplier<PaymentTransaction> paymentAction) {
        PaymentTransaction transaction = paymentAction.get();
        booking.setPaymentTransaction(transaction);
        booking.transitionTo(new ConfirmedState());
    }
    @Override public void cancel(Booking booking) { booking.transitionTo(new CancelledState()); }
}