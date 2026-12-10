package service;

import model.*;
import room.*;
import repository.*;
import pricing.*;
import payment.*;
import notification.*;
import error.*;
import state.*;
import java.time.*;
import java.util.*;

public final class HotelServiceImpl implements HotelService {

 private final BookingRepository bookings;
 private final RoomRepository rooms;
 private final HousekeepingTaskRepository tasks;
 private final PaymentService payments;
 private PricingPolicy pricing;
 private final RefundPolicy refunds;
 private final BookingEventPublisher events;
 private final Clock clock;

 public HotelServiceImpl(
         BookingRepository b,
         RoomRepository r,
         HousekeepingTaskRepository t,
         PaymentService p,
         PricingPolicy policy,
         RefundPolicy refund,
         BookingEventPublisher e,
         Clock c) {

  bookings = b;
  rooms = r;
  tasks = t;
  payments = p;
  pricing = policy;
  refunds = refund;
  events = e;
  clock = c;
 }

 public Booking bookRoom(
         Guest g,
         int rn,
         LocalDate in,
         LocalDate out,
         boolean bed,
         boolean pickup,
         boolean late,
         String req) {

  if (g == null) throw new InvalidBookingException("Guest is required");
  Room room = rooms.findByNumber(rn)
          .orElseThrow(() -> new RoomNotFoundException("Room " + rn + " not found"));

  if (room.status() == RoomStatus.MAINTENANCE) {
   throw new RoomNotAvailableException("Room " + rn + " is " + room.status());
  }

  DateRange dates = new DateRange(in, out);

  if (bookings.existsOverlapping(rn, dates)) {
   throw new RoomNotAvailableException("Room " + rn + " already booked for overlapping dates");
  }

  PriceCalculator calc = new BasePriceCalculator(room, dates.nights());

  if (bed) calc = new ExtraBedDecorator(calc, dates.nights());
  if (pickup) calc = new AirportPickupDecorator(calc, dates.nights());
  if (late) calc = new LateCheckoutDecorator(calc, dates.nights());

  Money total = pricing.apply(calc.calculate(), g, in, dates.nights());

  String id = UUID.randomUUID().toString();

  Booking b = Booking.builder()
          .id(id)
          .guest(g)
          .roomNumber(rn)
          .dates(in, out)
          .extraBed(bed)
          .airportPickup(pickup)
          .lateCheckout(late)
          .specialRequests(req)
          .total(total)
          .build();

  bookings.save(b);
  events.publish(new BookingEvent(b, "PENDING_CREATED"));

  return b;
 }

 private Booking get(String id) {
  return bookings.findById(id)
          .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + id));
 }

 public void pay(String id) {
  Booking b = get(id);

  b.state().validatePayment();
  String txn = payments.pay(b.total(), id);

  b.payment(payments.activeProvider(), txn);
  b.state().pay(b);

  bookings.save(b);
  events.publish(new BookingEvent(b, b.status()));
 }

 public void checkIn(String id) {
  Booking b = get(id);

  if (!LocalDate.now(clock).equals(b.dates().checkIn())) {
   throw new InvalidBookingException("Check-in is only allowed on " + b.dates().checkIn());
  }

  Room r = room(b.roomNumber());
  if (r.status() != RoomStatus.AVAILABLE)
   throw new RoomNotAvailableException("Room " + r.number() + " is " + r.status());

  b.state().checkIn(b);
  r.setStatus(RoomStatus.OCCUPIED);
  rooms.save(r);
  bookings.save(b);

  events.publish(new BookingEvent(b, b.status()));
 }

 public void checkOut(String id) {
  Booking b = get(id);

  b.state().checkOut(b);
  Room r = room(b.roomNumber());
  r.setStatus(RoomStatus.DIRTY);
  rooms.save(r);
  bookings.save(b);

  HouseKeepingTask t = new HouseKeepingTask(
          UUID.randomUUID().toString(),
          b.roomNumber(),
          b.id(),
          LocalDateTime.now(clock)
  );

  tasks.save(t);
  events.publish(new BookingEvent(b, b.status()));
 }

 public Money cancel(String id) {
  Booking b = get(id);

  b.state().validateCancellation();

  Money refund = Money.of("0.00");

  if (b.state().requiresRefund()) {
   refund = refunds.refund(b, LocalDate.now(clock));

   if (refund.isPositive()) {
    payments.refund(b.paymentProvider(), b.transactionId(), refund);
    b.addRefund(refund);
   }
  }

  b.state().cancel(b);
  bookings.save(b);
  events.publish(new BookingEvent(b, b.status()));

  return refund;
 }

 public void markNoShow(String id) {
  Booking b = get(id);

  if (LocalDate.now(clock).isBefore(b.dates().checkIn())) {
   throw new InvalidBookingException("No-show can only be marked on/after check-in date");
  }

  b.state().noShow(b);
  bookings.save(b);
  events.publish(new BookingEvent(b, b.status()));
 }

 public void cleanRoom(int n) {
  Room r = room(n);

  if (r.status() != RoomStatus.DIRTY) {
   throw new InvalidBookingException("Room is not DIRTY");
  }

  tasks.findAll().stream()
          .filter(t -> t.roomNumber() == n && !t.completed())
          .forEach(t -> {
           t.complete();
           tasks.save(t);
          });

  r.setStatus(RoomStatus.AVAILABLE);
  rooms.save(r);
 }

 public Booking booking(String id) {
  return get(id);
 }

 public void undoCreation(Booking b) {
  if (get(b.id()) != b || !b.state().canRemoveUnpaid())
   throw new InvalidStateTransitionException("Only an unpaid pending booking can be removed");
  bookings.delete(b.id());
  events.publish(new BookingEvent(b, "UNDO_CREATE"));
 }

 public void redoCreation(Booking b) {
  if (bookings.findById(b.id()).isPresent() || !b.state().canRemoveUnpaid())
   throw new InvalidStateTransitionException("Cannot restore booking");
  ensureBookable(b);
  bookings.save(b);
  events.publish(new BookingEvent(b, "REDO_CREATE"));
 }

 private void ensureBookable(Booking b) {
  if (room(b.roomNumber()).status() == RoomStatus.MAINTENANCE
          || bookings.existsOverlapping(b.roomNumber(), b.dates()))
   throw new RoomNotAvailableException("Room is unavailable for restored booking");
 }

 private void requireState(Booking b, BookingState expected) {
  if (b.state() != expected)
   throw new InvalidStateTransitionException("Booking has changed since command execution");
 }

 public void undoCheckIn(String id, BookingState expected, BookingState previous) {
  Booking b = get(id);
  requireState(b, expected);
  Room r = room(b.roomNumber());
  if (r.status() != RoomStatus.OCCUPIED)
   throw new InvalidStateTransitionException("Room is no longer occupied");
  b.transition(previous);
  r.setStatus(RoomStatus.AVAILABLE);
  bookings.save(b);
  rooms.save(r);
  events.publish(new BookingEvent(b, "UNDO_CHECK_IN"));
 }

 public void undoCheckOut(String id, BookingState expected, BookingState previous) {
  Booking b = get(id);
  requireState(b, expected);
  Room r = room(b.roomNumber());
  List<HouseKeepingTask> related = tasks.findAll().stream()
          .filter(t -> t.bookingId().equals(id))
          .toList();
  if (r.status() != RoomStatus.DIRTY || related.size() != 1 || related.get(0).completed())
   throw new InvalidStateTransitionException("Cannot undo check-out after cleaning or room change");
  tasks.delete(related.get(0).id());
  b.transition(previous);
  r.setStatus(RoomStatus.OCCUPIED);
  bookings.save(b);
  rooms.save(r);
  events.publish(new BookingEvent(b, "UNDO_CHECK_OUT"));
 }

 public void undoCancellation(String id, BookingState expected, BookingState previous) {
  Booking b = get(id);
  requireState(b, expected);
  if (b.hasPaidRefund())
   throw new RefundNotAllowedException("A refunded cancellation cannot be undone");
  ensureBookable(b);
  b.transition(previous);
  bookings.save(b);
  events.publish(new BookingEvent(b, "UNDO_CANCEL"));
 }

 private Room room(int n) {
  return rooms.findByNumber(n)
          .orElseThrow(() -> new RoomNotFoundException("Room " + n + " not found"));
 }

 public List<Booking> bookings() {
  return bookings.findAll();
 }

 public List<HouseKeepingTask> tasks() {
  return tasks.findAll();
 }

 public void setPricingPolicy(PricingPolicy p) {
  pricing = Objects.requireNonNull(p);
 }
}