package service;

import command.*;
import error.*;
import model.*;
import payment.PaymentService;
import pricing.RamadanOfferPolicy;
import repository.RoomRepository;
import room.RoomStatus;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;


public final class AcceptanceScenarioRunner {

 public record Context(HotelServiceImpl hotel, ReportService reports, PaymentService payments,
                       RoomRepository rooms, CommandHistory history) {}

 private final Function<LocalDate, Context> factory;
 private int passed, failed;
 private static final LocalDate MARCH = LocalDate.of(2027, 3, 10);

 public AcceptanceScenarioRunner(Function<LocalDate, Context> factory) {
  this.factory = factory;
 }

 private Guest guest(Guest.Membership member, String phone) {
  return new Guest(UUID.randomUUID().toString(), "Test Guest", "guest@example.com", phone, member);
 }

 private Booking book(Context c, int room, LocalDate in, int nights, Guest.Membership member,
                      boolean bed, boolean pickup, boolean late) {
  return c.hotel().bookRoom(guest(member, null), room, in, in.plusDays(nights), bed, pickup, late, "");
 }

 private Booking p1(Context c) {
  return book(c, 101, MARCH, 3, Guest.Membership.REGULAR, false, false, false);
 }

 private Booking p2(Context c) {
  return book(c, 201, LocalDate.of(2027, 11, 5), 2, Guest.Membership.SILVER, true, false, false);
 }

 private Booking p3(Context c) {
  return book(c, 301, LocalDate.of(2027, 7, 1), 8, Guest.Membership.GOLD, false, true, true);
 }

 private Context context(LocalDate date) {
  return factory.apply(date);
 }

 private Context context() {
  return context(MARCH);
 }

 private void check(String id, String expected, Supplier<String> operation) {
  String actual;
  try {
   actual = operation.get();
  } catch (RuntimeException e) {
   actual = "ERROR: " + e.getClass().getSimpleName() + ": " + e.getMessage();
  }
  boolean ok = expected.equals(actual);
  if (ok) passed++;
  else failed++;
  System.out.println(id + " | Expected: " + expected + " | Actual: " + actual + " | " + (ok ? "PASS" : "FAIL"));
 }

 private String rejects(Class<? extends RuntimeException> type, Runnable action) {
  try {
   action.run();
   return "NOT REJECTED";
  } catch (RuntimeException e) {
   System.out.println("Rejected: " + e.getMessage());
   return type.isInstance(e) ? e.getClass().getSimpleName() : "Unexpected " + e;
  }
 }

 private String capture(Runnable action) {
  ByteArrayOutputStream buffer = new ByteArrayOutputStream();
  PrintStream original = System.out;
  try (PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
   System.setOut(output);
   action.run();
  } finally {
   System.setOut(original);
  }
  String log = buffer.toString(StandardCharsets.UTF_8);
  original.print(log);
  return log;
 }

 private String roomStatus(Context c, Booking b) {
  return c.rooms().findByNumber(b.roomNumber()).orElseThrow().status().name();
 }

 private String stateAndTasks(Context c, Booking b) {
  return b.status() + "/" + roomStatus(c, b) + "/" + c.hotel().tasks().size();
 }

 private Booking checkedOut(Context c) {
  Booking b = p1(c);
  c.hotel().pay(b.id());
  c.history().execute(new CheckInCommand(c.hotel(), b.id()));
  c.history().execute(new CheckOutCommand(c.hotel(), b.id()));
  return b;
 }

 private String refund(LocalDate date) {
  Context c = context(date);
  Booking b = p1(c);
  c.hotel().pay(b.id());
  Money amount = c.hotel().cancel(b.id());
  if (!b.status().equals("CANCELLED") || !b.refunded().toString().equals(amount.toString()))
   return "Incorrect cancellation/refund state";
  return amount.toString();
 }

 public void run() {
  passed = failed = 0;

  System.out.println("\n--- PRICING ---");
  check("P1", "174.00", () -> p1(context()).total().toString());
  check("P2", "231.42", () -> p2(context()).total().toString());
  check("P3", "1702.56", () -> p3(context()).total().toString());
  check("P4", "266.22", () -> {
   Context c = context();
   c.hotel().setPricingPolicy(new RamadanOfferPolicy());
   return book(c, 201, LocalDate.of(2027, 2, 15), 3, Guest.Membership.REGULAR, false, false, false).total().toString();
  });
  check("P5", "231.42 -> 231.42; new=207.06", () -> {
   Context c = context();
   Booking b = p2(c);
   String before = b.total().toString();
   c.hotel().setPricingPolicy(new RamadanOfferPolicy());
   Booking newBooking = book(c, 202, LocalDate.of(2027, 11, 5), 2, Guest.Membership.SILVER, true, false, false);
   return before + " -> " + c.hotel().booking(b.id()).total() + "; new=" + newBooking.total();
  });

  System.out.println("\n--- PAYMENTS ---");
  check("Y1", "CONFIRMED", () -> {
   Context c = context();
   Booking b = p1(c);
   c.hotel().pay(b.id());
   return b.status();
  });
  Context y = context();
  Booking[] large = new Booking[1];
  check("Y2", "3784.50/PaymentDeclinedException/PENDING", () -> {
   large[0] = book(y, 301, LocalDate.of(2027, 11, 1), 20, Guest.Membership.REGULAR, false, false, false);
   y.payments().use("GLOBALPAY");
   return large[0].total() + "/" + rejects(PaymentDeclinedException.class, () -> y.hotel().pay(large[0].id())) + "/" + large[0].status();
  });
  check("Y3", "CONFIRMED/PAYFAST", () -> {
   y.payments().use("PAYFAST");
   y.hotel().pay(large[0].id());
   return large[0].status() + "/" + large[0].paymentProvider();
  });

  System.out.println("\n--- REFUNDS ---");
  check("R1", "174.00", () -> refund(MARCH.minusDays(9)));
  check("R2", "87.00", () -> refund(MARCH.minusDays(4)));
  check("R3", "0.00", () -> refund(MARCH.minusDays(1)));
  check("R4", "1702.56", () -> {
   Context c = context(LocalDate.of(2027, 6, 30));
   Booking b = p3(c);
   c.hotel().pay(b.id());
   return c.hotel().cancel(b.id()).toString();
  });
  check("R5", "CANCELLED/0.00", () -> {
   Context c = context();
   Booking b = p1(c);
   Money refund = c.hotel().cancel(b.id());
   return b.status() + "/" + refund;
  });

  System.out.println("\n--- LIFECYCLE ---");
  check("L1", "RoomNotAvailableException", () -> {
   Context c = context();
   book(c, 201, MARCH, 3, Guest.Membership.REGULAR, false, false, false);
   return rejects(RoomNotAvailableException.class, () -> book(c, 201, MARCH.plusDays(2), 2, Guest.Membership.REGULAR, false, false, false));
  });
  check("L2", "PENDING", () -> {
   Context c = context();
   book(c, 201, MARCH, 3, Guest.Membership.REGULAR, false, false, false);
   return book(c, 201, MARCH.plusDays(3), 2, Guest.Membership.REGULAR, false, false, false).status();
  });
  check("L3", "RoomNotAvailableException", () -> {
   Context c = context();
   return rejects(RoomNotAvailableException.class, () -> book(c, 302, MARCH, 3, Guest.Membership.REGULAR, false, false, false));
  });
  check("L4", "InvalidStateTransitionException", () -> {
   Context c = context();
   Booking b = p1(c);
   return rejects(InvalidStateTransitionException.class, () -> c.hotel().checkIn(b.id()));
  });
  check("L5", "CHECKED_OUT/DIRTY/1/notifications=true/audit=true", () -> {
   Context c = context();
   Booking[] b = new Booking[1];
   String log = capture(() -> {
    b[0] = c.hotel().bookRoom(guest(Guest.Membership.REGULAR, "0591234567"), 101, MARCH, MARCH.plusDays(3), false, false, false, "");
    c.hotel().pay(b[0].id());
    c.hotel().checkIn(b[0].id());
    c.hotel().checkOut(b[0].id());
   });
   boolean notifications = true, audit = true;
   for (String action : new String[]{"PENDING_CREATED", "CONFIRMED", "CHECKED_IN", "CHECKED_OUT"}) {
    notifications &= log.lines().anyMatch(l -> l.startsWith("[EMAIL") && l.contains(action));
    notifications &= log.lines().anyMatch(l -> l.startsWith("[SMS") && l.contains(action));
    audit &= log.lines().anyMatch(l -> l.startsWith("[AUDIT") && l.contains("-> " + action));
   }
   notifications &= log.contains("[HOUSEKEEPING]");
   return stateAndTasks(c, b[0]) + "/notifications=" + notifications + "/audit=" + audit;
  });
  check("L6", "AVAILABLE/true", () -> {
   Context c = context();
   Booking b = checkedOut(c);
   c.hotel().cleanRoom(b.roomNumber());
   return roomStatus(c, b) + "/" + c.hotel().tasks().get(0).completed();
  });
  check("L7", "email=true/sms=false", () -> {
   Context c = context();
   Booking b = p1(c);
   String log = capture(() -> c.hotel().pay(b.id()));
   return "email=" + log.contains("[EMAIL") + "/sms=" + log.contains("[SMS");
  });
  check("L8", "InvalidEmailException", () ->
          rejects(InvalidEmailException.class, () -> new Guest("bad", "Guest", "ahmad.mail.com", null, Guest.Membership.REGULAR)));

  System.out.println("\n--- UNDO / REDO ---");
  Context u = context();
  Booking[] b = new Booking[1];
  check("U1", "CHECKED_IN/OCCUPIED/0", () -> {
   b[0] = checkedOut(u);
   u.history().undo();
   return stateAndTasks(u, b[0]);
  });
  check("U2", "CHECKED_OUT/DIRTY/1", () -> {
   u.history().redo();
   return stateAndTasks(u, b[0]);
  });
  check("U3", "RefundNotAllowedException/CANCELLED/174.00", () -> {
   Context c = context(MARCH.minusDays(9));
   Booking paid = p1(c);
   c.hotel().pay(paid.id());
   c.history().execute(new CancelBookingCommand(c.hotel(), paid.id()));
   return rejects(RefundNotAllowedException.class, c.history()::undo) + "/" + paid.status() + "/" + paid.refunded();
  });

  System.out.println("\nPassed: " + passed + " | Failed: " + failed + " | Total: " + (passed + failed));
 }
}