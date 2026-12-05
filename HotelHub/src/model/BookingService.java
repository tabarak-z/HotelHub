package model;

import error.BookingNotFoundException;
import error.RefundNotAllowedException;
import error.RoomNotAvailableException;
import error.RoomNotFoundException;
import payment.PaymentService;
import payment.PaymentTransaction;
import pricing.PricingService;
import pricing.RefundService;
import room.Room;
import room.RoomRepository;
import room.RoomStatus;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public final class BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final PaymentService payments;
    private final RefundService refunds;
    private final BookingEventPublisher events;
    private final Clock clock;

    public BookingService(BookingRepository bookings, RoomRepository rooms, PricingService pricing,
                          PaymentService payments, RefundService refunds, BookingEventPublisher events, Clock clock) {
        this.bookings = Objects.requireNonNull(bookings);
        this.rooms = Objects.requireNonNull(rooms);
        this.pricing = Objects.requireNonNull(pricing);
        this.payments = Objects.requireNonNull(payments);
        this.refunds = Objects.requireNonNull(refunds);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
    }

    public Booking createBooking(Guest guest, int roomNumber, DateRange dates,
                                 Set<BookingExtra> extras, String specialRequests) {
        Room room = rooms.findByNumber(roomNumber).orElseThrow(() -> new RoomNotFoundException(String.valueOf(roomNumber)));
        if (!room.isBookable()) throw new RoomNotAvailableException(roomNumber + " is under maintenance");
        if (bookings.existsOverlapping(roomNumber, dates))
            throw new RoomNotAvailableException(roomNumber + " already has an overlapping booking");
        Money total = pricing.calculate(room, dates, extras, guest.membershipLevel());
        Booking booking = new BookingBuilder().guest(guest).room(room).dates(dates)
                .extras(extras).specialRequests(specialRequests).build(total);
        bookings.save(booking);
        publish(booking, BookingEventType.BOOKING_CREATED);
        return booking;
    }

    public void redoCreate(Booking booking) {
        if (!booking.getRoom().isBookable()) throw new RoomNotAvailableException(booking.getRoom().getNumber() + " is under maintenance");
        if (bookings.existsOverlapping(booking.getRoom().getNumber(), booking.getDates()))
            throw new RoomNotAvailableException("room has an overlapping booking");
        bookings.save(booking);
        publish(booking, BookingEventType.BOOKING_CREATED);
    }

    public void undoCreate(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING || booking.isPaid())
            throw new RefundNotAllowedException("only an unpaid PENDING booking can be removed by undo");
        bookings.delete(booking.getId());
    }

    public PaymentTransaction pay(Booking booking) {
        booking.pay(() -> payments.charge(booking.getTotalPrice(), booking.getId()));
        PaymentTransaction transaction = booking.getPaymentTransaction().orElseThrow();
        publish(booking, BookingEventType.PAYMENT_CONFIRMED);
        return transaction;
    }

    public void checkIn(Booking booking) {
        if (booking.getRoom().getStatus() != RoomStatus.AVAILABLE)
            throw new RoomNotAvailableException("room " + booking.getRoom().getNumber() + " must be cleaned and AVAILABLE before check-in");
        booking.checkIn(LocalDate.now(clock));
        booking.getRoom().occupy();
        publish(booking, BookingEventType.CHECKED_IN);
    }

    public void checkOut(Booking booking) {
        booking.checkOut();
        booking.getRoom().markDirty();
        publish(booking, BookingEventType.CHECKED_OUT);
    }

    public Money cancelBooking(Booking booking) {
        Money refund = Money.zero();
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            refund = refunds.calculate(booking, LocalDate.now(clock));
            if (refund.isPositive()) {
                PaymentTransaction transaction = booking.getPaymentTransaction()
                        .orElseThrow(() -> new IllegalStateException("confirmed booking has no payment transaction"));
                payments.refund(transaction, refund);
                booking.addRefund(refund);
            }
        }
        booking.cancel();
        publish(booking, BookingEventType.CANCELLED);
        return refund;
    }

    public void undoCancellation(Booking booking) {
        if (booking.getRefundTotal().isPositive())
            throw new RefundNotAllowedException("a cancellation with a refund already paid cannot be undone");
        if (booking.getStatus() != BookingStatus.CANCELLED)
            throw new RefundNotAllowedException("booking is not cancelled");
        booking.restorePreviousState();
        publish(booking, BookingEventType.CANCELLATION_UNDONE);
    }

    public void markNoShow(Booking booking) {
        booking.markNoShow(LocalDate.now(clock));
        publish(booking, BookingEventType.NO_SHOW);
    }

    public void undoCheckIn(Booking booking) {
        if (booking.getStatus() != BookingStatus.CHECKED_IN)
            throw new IllegalStateException("only a CHECKED_IN booking can undo check-in");
        booking.forceState(new ConfirmedState());
        booking.getRoom().markAvailable();
        publish(booking, BookingEventType.CHECK_IN_UNDONE);
    }

    public void undoCheckOut(Booking booking) {
        if (booking.getStatus() != BookingStatus.CHECKED_OUT)
            throw new IllegalStateException("only a CHECKED_OUT booking can undo check-out");
        booking.forceState(new CheckedInState());
        booking.getRoom().restoreStatus(RoomStatus.OCCUPIED);
        publish(booking, BookingEventType.CHECK_OUT_UNDONE);
    }

    public Booking getBooking(String id) {
        return bookings.findById(id).orElseThrow(() -> new BookingNotFoundException(id));
    }
    public List<Booking> getAllBookings() { return bookings.findAll(); }
    private void publish(Booking booking, BookingEventType type) {
        events.publish(new BookingEvent(booking, type, LocalDateTime.now(clock)));
    }
}