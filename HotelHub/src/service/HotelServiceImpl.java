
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

  Room room = rooms.findByNumber(rn)
          .orElseThrow(() -> new RoomNotFoundException("Room " + rn + " not found"));

  if (room.status() != RoomStatus.AVAILABLE) {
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

  b.state().checkIn(b);
  r.setStatus(RoomStatus.OCCUPIED);

  events.publish(new BookingEvent(b, b.status()));
 }

 public void checkOut(String id) {
  Booking b = get(id);

  b.state().checkOut(b);
  room(b.roomNumber()).setStatus(RoomStatus.DIRTY);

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

  boolean confirmed = b.status().equals("CONFIRMED");

  b.state().cancel(b);

  Money refund = Money.of("0.00");

  if (confirmed) {
   refund = refunds.refund(b, LocalDate.now(clock));

   if (refund.isPositive()) {
    payments.refund(b.paymentProvider(), b.transactionId(), refund);
    b.addRefund(refund);
   }
  }

  events.publish(new BookingEvent(b, b.status()));

  return refund;
 }

 public void markNoShow(String id) {
  Booking b = get(id);

  if (LocalDate.now(clock).isBefore(b.dates().checkIn())) {
   throw new InvalidBookingException("No-show can only be marked on/after check-in date");
  }

  b.state().noShow(b);
  events.publish(new BookingEvent(b, b.status()));
 }

 public void cleanRoom(int n) {
  Room r = room(n);

  if (r.status() != RoomStatus.DIRTY) {
   throw new InvalidBookingException("Room is not DIRTY");
  }

  tasks.findAll().stream()
          .filter(t -> t.roomNumber() == n && !t.completed())
          .forEach(HouseKeepingTask::complete);

  r.setStatus(RoomStatus.AVAILABLE);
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
