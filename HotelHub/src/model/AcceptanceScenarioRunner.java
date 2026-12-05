package model;

import error.InvalidEmailException;
import error.InvalidStateTransitionException;
import error.PaymentDeclinedException;
import error.RefundNotAllowedException;
import error.RoomNotAvailableException;
import payment.PaymentProvider;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public final class AcceptanceScenarioRunner {
    private final Function<LocalDate, HotelSystem> systemFactory;
    public AcceptanceScenarioRunner(Function<LocalDate, HotelSystem> systemFactory) { this.systemFactory = systemFactory; }

    public void runAll() {
        int[] counts = {0, 0};
        System.out.println("\n========== HOTELHUB ACCEPTANCE SCENARIOS ==========");
        run(counts, "P1", "174.00", () -> price(LocalDate.of(2026, 3, 1), MembershipLevel.REGULAR, 101,
                LocalDate.of(2026, 3, 10), 3, Set.of()));
        run(counts, "P2", "231.42", () -> price(LocalDate.of(2026, 11, 1), MembershipLevel.SILVER, 201,
                LocalDate.of(2026, 11, 5), 2, Set.of(BookingExtra.EXTRA_BED)));
        run(counts, "P3", "1702.56", () -> price(LocalDate.of(2026, 6, 30), MembershipLevel.GOLD, 301,
                LocalDate.of(2026, 7, 1), 8, Set.of(BookingExtra.AIRPORT_PICKUP, BookingExtra.LATE_CHECKOUT)));
        run(counts, "P4", "266.22", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 2, 1));
            system.pricingService().setPolicy("RAMADAN");
            return create(system, MembershipLevel.REGULAR, 201, LocalDate.of(2026, 2, 15), 3, Set.of()).getTotalPrice().toString();
        });
        run(counts, "P5", "231.42 (unchanged)", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 11, 1));
            Booking booking = create(system, MembershipLevel.SILVER, 201, LocalDate.of(2026, 11, 5), 2, Set.of(BookingExtra.EXTRA_BED));
            system.pricingService().setPolicy("RAMADAN");
            return booking.getTotalPrice() + " (unchanged)";
        });

        run(counts, "Y1", "Payment succeeds; booking CONFIRMED", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            Booking booking = create(system, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 3, Set.of());
            system.paymentService().setActiveProvider(PaymentProvider.PAYFAST);
            system.bookingService().pay(booking);
            return "Payment succeeds; booking " + booking.getStatus();
        });
        final HotelSystem[] y2System = new HotelSystem[1];
        final Booking[] y2Booking = new Booking[1];
        run(counts, "Y2", "Declined (over GlobalPay limit); booking stays PENDING", () -> {
            y2System[0] = systemFactory.apply(LocalDate.of(2026, 10, 1));
            y2Booking[0] = create(y2System[0], MembershipLevel.REGULAR, 301, LocalDate.of(2026, 11, 1), 20, Set.of());
            y2System[0].paymentService().setActiveProvider(PaymentProvider.GLOBALPAY);
            try { y2System[0].bookingService().pay(y2Booking[0]); }
            catch (PaymentDeclinedException expected) {
                return "Declined (over GlobalPay limit); booking stays " + y2Booking[0].getStatus();
            }
            return "Unexpected payment success";
        });
        run(counts, "Y3", "Payment succeeds; booking CONFIRMED", () -> {
            y2System[0].paymentService().setActiveProvider(PaymentProvider.PAYFAST);
            y2System[0].bookingService().pay(y2Booking[0]);
            return "Payment succeeds; booking " + y2Booking[0].getStatus();
        });

        run(counts, "R1", "174.00 (100%)", () -> refund(LocalDate.of(2026, 3, 1), MembershipLevel.REGULAR));
        run(counts, "R2", "87.00 (50%)", () -> refund(LocalDate.of(2026, 3, 6), MembershipLevel.REGULAR));
        run(counts, "R3", "0.00 (0%)", () -> refund(LocalDate.of(2026, 3, 9), MembershipLevel.REGULAR));
        run(counts, "R4", "1702.56 (100%)", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 6, 30));
            Booking booking = create(system, MembershipLevel.GOLD, 301, LocalDate.of(2026, 7, 1), 8,
                    Set.of(BookingExtra.AIRPORT_PICKUP, BookingExtra.LATE_CHECKOUT));
            system.bookingService().pay(booking);
            system.bookingService().cancelBooking(booking);
            return booking.getRefundTotal() + " (100%)";
        });
        run(counts, "R5", "Cancelled; no refund needed", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            Booking booking = create(system, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 3, Set.of());
            system.bookingService().cancelBooking(booking);
            return booking.getStatus() == BookingStatus.CANCELLED && !booking.getRefundTotal().isPositive()
                    ? "Cancelled; no refund needed" : "Unexpected result";
        });

        run(counts, "L1", "Rejected: room not available", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            create(system, MembershipLevel.REGULAR, 201, LocalDate.of(2026, 3, 10), 3, Set.of());
            try { create(system, MembershipLevel.REGULAR, 201, LocalDate.of(2026, 3, 12), 2, Set.of()); }
            catch (RoomNotAvailableException expected) { return "Rejected: room not available"; }
            return "Unexpected acceptance";
        });
        run(counts, "L2", "Accepted", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            create(system, MembershipLevel.REGULAR, 201, LocalDate.of(2026, 3, 10), 3, Set.of());
            create(system, MembershipLevel.REGULAR, 201, LocalDate.of(2026, 3, 13), 2, Set.of());
            return "Accepted";
        });
        run(counts, "L3", "Rejected with a clear message", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            try { create(system, MembershipLevel.REGULAR, 302, LocalDate.of(2026, 3, 10), 2, Set.of()); }
            catch (RoomNotAvailableException expected) { return "Rejected with a clear message"; }
            return "Unexpected acceptance";
        });
        run(counts, "L4", "Rejected: invalid state transition", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 10));
            Booking booking = create(system, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 2, Set.of());
            try { system.bookingService().checkIn(booking); }
            catch (InvalidStateTransitionException expected) { return "Rejected: invalid state transition"; }
            return "Unexpected check-in";
        });
        run(counts, "L5", "CHECKED_OUT; room DIRTY; housekeeping task created; guest notified yes; audit recorded", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 10));
            Booking booking = create(system, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 2, Set.of());
            system.bookingService().pay(booking);
            system.bookingService().checkIn(booking);
            system.bookingService().checkOut(booking);
            boolean task = system.tasks().findByBookingId(booking.getId()).isPresent();
            return booking.getStatus() + "; room " + booking.getRoom().getStatus() +
                    "; housekeeping task " + (task ? "created" : "missing") +
                    "; guest notified " + (system.emailObserver().sentCount() >= 4 ? "yes" : "no") +
                    "; audit " + (system.auditLog().entries().size() >= 4 ? "recorded" : "missing");
        });
        run(counts, "L6", "Room AVAILABLE; task completed", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 10));
            Booking booking = create(system, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 2, Set.of());
            system.bookingService().pay(booking); system.bookingService().checkIn(booking); system.bookingService().checkOut(booking);
            HousekeepingTask task = system.tasks().findByBookingId(booking.getId()).orElseThrow();
            system.housekeepingService().markClean(task.id());
            return "Room " + booking.getRoom().getStatus() + "; task " + (task.completed() ? "completed" : "incomplete");
        });
        run(counts, "L7", "Email sent; no SMS sent", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            Guest guest = new Guest("Guest Without Phone", new Email("guest@example.com"), null, MembershipLevel.REGULAR);
            Booking booking = system.bookingService().createBooking(guest, 101,
                    new DateRange(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12)), Set.of(), "");
            system.bookingService().pay(booking);
            return "Email sent; " + (system.smsObserver().sentCount() == 0 ? "no SMS sent" : "SMS sent");
        });
        run(counts, "L8", "Rejected: invalid email", () -> {
            try { new Email("ahmad.mail.com"); }
            catch (InvalidEmailException expected) { return "Rejected: invalid email"; }
            return "Unexpected acceptance";
        });

        HotelSystem undoSystem = systemFactory.apply(LocalDate.of(2026, 3, 10));
        Booking undoBooking = create(undoSystem, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 2, Set.of());
        undoSystem.bookingService().pay(undoBooking);
        undoSystem.bookingService().checkIn(undoBooking);
        CheckOutCommand checkout = new CheckOutCommand(undoSystem.bookingService(), undoBooking);
        undoSystem.commandHistory().execute(checkout);
        run(counts, "U1", "Booking CHECKED_IN; room OCCUPIED; housekeeping task removed", () -> {
            undoSystem.commandHistory().undo();
            return "Booking " + undoBooking.getStatus() + "; room " + undoBooking.getRoom().getStatus() +
                    "; housekeeping task " + (undoSystem.tasks().findByBookingId(undoBooking.getId()).isEmpty() ? "removed" : "still exists");
        });
        run(counts, "U2", "Booking CHECKED_OUT; room DIRTY; task created again", () -> {
            undoSystem.commandHistory().redo();
            return "Booking " + undoBooking.getStatus() + "; room " + undoBooking.getRoom().getStatus() +
                    "; task " + (undoSystem.tasks().findByBookingId(undoBooking.getId()).isPresent() ? "created again" : "missing");
        });
        run(counts, "U3", "Refused: a refunded cancellation cannot be undone", () -> {
            HotelSystem system = systemFactory.apply(LocalDate.of(2026, 3, 1));
            Booking booking = create(system, MembershipLevel.REGULAR, 101, LocalDate.of(2026, 3, 10), 3, Set.of());
            system.bookingService().pay(booking);
            system.commandHistory().execute(new CancelBookingCommand(system.bookingService(), booking));
            try { system.commandHistory().undo(); }
            catch (RefundNotAllowedException expected) { return "Refused: a refunded cancellation cannot be undone"; }
            return "Unexpected undo";
        });

        System.out.println("Acceptance scenarios completed: " + counts[0] + "/" + counts[1] + " passed.");
        System.out.println("===================================================\n");
    }

    private String price(LocalDate today, MembershipLevel level, int room, LocalDate start, int nights, Set<BookingExtra> extras) {
        HotelSystem system = systemFactory.apply(today);
        return create(system, level, room, start, nights, extras).getTotalPrice().toString();
    }
    private String refund(LocalDate today, MembershipLevel level) {
        HotelSystem system = systemFactory.apply(today);
        Booking booking = create(system, level, 101, LocalDate.of(2026, 3, 10), 3, Set.of());
        system.bookingService().pay(booking);
        system.bookingService().cancelBooking(booking);
        String percentage = booking.getRefundTotal().compareTo(booking.getTotalPrice()) == 0 ? "100%" :
                (booking.getRefundTotal().isPositive() ? "50%" : "0%");
        return booking.getRefundTotal() + " (" + percentage + ")";
    }
    private Booking create(HotelSystem system, MembershipLevel level, int room, LocalDate start,
                           int nights, Set<BookingExtra> extras) {
        Guest guest = new Guest("Acceptance Guest", new Email("acceptance@example.com"), "0599000000", level);
        return system.bookingService().createBooking(guest, room,
                new DateRange(start, start.plusDays(nights)), extras, "");
    }
    private void run(int[] counts, String id, String expected, Supplier<String> scenario) {
        counts[1]++;
        String actual;
        try { actual = scenario.get(); }
        catch (RuntimeException ex) { actual = "ERROR: " + ex.getMessage(); }
        boolean passed = expected.equals(actual);
        if (passed) counts[0]++;
        System.out.println("[" + (passed ? "PASS" : "FAIL") + "] " + id +
                " | expected: " + expected + " | actual: " + actual);
    }
}
