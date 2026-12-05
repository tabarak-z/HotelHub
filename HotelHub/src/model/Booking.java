package model;

import payment.PaymentTransaction;
import room.Room;
import java.util.*;

public final class Booking {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final Set<BookingExtra> extras;
    private final String specialRequests;
    private final Money totalPrice;
    private BookingState state = new PendingState();
    private BookingState previousState;
    private PaymentTransaction paymentTransaction;
    private Money refundTotal = Money.zero();

    Booking(String id, Guest guest, Room room, DateRange dates, Set<BookingExtra> extras,
            String specialRequests, Money totalPrice) {
        this.id = Objects.requireNonNull(id);
        this.guest = Objects.requireNonNull(guest);
        this.room = Objects.requireNonNull(room);
        this.dates = Objects.requireNonNull(dates);
        this.extras = Collections.unmodifiableSet(extras.isEmpty() ? EnumSet.noneOf(BookingExtra.class) : EnumSet.copyOf(extras));
        this.specialRequests = specialRequests == null ? "" : specialRequests.trim();
        this.totalPrice = Objects.requireNonNull(totalPrice);
    }

    public String getId() { return id; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public DateRange getDates() { return dates; }
    public Set<BookingExtra> getExtras() { return extras; }
    public String getSpecialRequests() { return specialRequests; }
    public Money getTotalPrice() { return totalPrice; }
    public BookingStatus getStatus() { return state.status(); }
    public Money getRefundTotal() { return refundTotal; }
    public Optional<PaymentTransaction> getPaymentTransaction() { return Optional.ofNullable(paymentTransaction); }
    public boolean isPaid() { return paymentTransaction != null; }

    public void pay(java.util.function.Supplier<PaymentTransaction> paymentAction) {
        state.pay(this, Objects.requireNonNull(paymentAction));
    }
    void setPaymentTransaction(PaymentTransaction transaction) {
        this.paymentTransaction = Objects.requireNonNull(transaction);
    }
    public void checkIn(java.time.LocalDate today) { state.checkIn(this, today); }
    public void checkOut() { state.checkOut(this); }
    public void cancel() { state.cancel(this); }
    public void markNoShow(java.time.LocalDate today) { state.markNoShow(this, today); }

    void transitionTo(BookingState next) {
        previousState = state;
        state = Objects.requireNonNull(next);
    }
    void forceState(BookingState next) { state = Objects.requireNonNull(next); }
    void restorePreviousState() {
        if (previousState == null) throw new IllegalStateException("No previous booking state is available");
        state = previousState;
        previousState = null;
    }
    public void addRefund(Money amount) { refundTotal = refundTotal.add(amount); }
    @Override public String toString() {
        return "Booking{" + id + ", guest=" + guest.name() + ", room=" + room.getNumber() +
                ", dates=" + dates.checkIn() + ".." + dates.checkOut() + ", status=" + getStatus() +
                ", total=" + totalPrice + "}";
    }
}