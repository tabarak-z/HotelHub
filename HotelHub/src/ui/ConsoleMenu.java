package ui;

import model.*;
import command.*;
import payment.PaymentService;
import pricing.RamadanOfferPolicy;
import pricing.StandardPricingPolicy;
import repository.RoomRepository;
import room.Room;
import service.AcceptanceScenarioRunner;
import service.HotelServiceImpl;
import service.ReportService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * Console interface for the three HotelHub user roles.
 */
public final class ConsoleMenu {
    private final HotelServiceImpl hotel;
    private final ReportService reports;
    private final PaymentService payments;
    private final RoomRepository rooms;
    private final CommandHistory history;
    private final AcceptanceScenarioRunner scenarios;
    private final Scanner in = new Scanner(System.in);

    public ConsoleMenu(HotelServiceImpl hotel, ReportService reports,
                       PaymentService payments, RoomRepository rooms, CommandHistory history, AcceptanceScenarioRunner scenarios) {
        this.hotel = hotel;
        this.reports = reports;
        this.payments = payments;
        this.rooms = rooms;
        this.history = history;
        this.scenarios = scenarios;
    }

    public void run() {
        boolean running = true;
        while (running) {
            header("HOTELHUB MANAGEMENT SYSTEM");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("4. Run Acceptance Scenarios");
            System.out.println("0. Exit");
            int choice = readInt("Select your role: ");

            switch (choice) {
                case 1 -> receptionistMenu();
                case 2 -> housekeepingMenu();
                case 3 -> managerMenu();
                case 4 -> runAcceptanceScenarios();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        System.out.println("\nThank you for using HotelHub. Goodbye!");
    }

    private void receptionistMenu() {
        boolean back = false;
        while (!back) {
            header("RECEPTIONIST MENU");
            System.out.println("1. Create Booking");
            System.out.println("2. List Bookings");
            System.out.println("3. Pay for Booking");
            System.out.println("4. Check In");
            System.out.println("5. Check Out");
            System.out.println("6. Cancel Booking");
            System.out.println("7. Mark No Show");
            System.out.println("8. Undo");
            System.out.println("9. Redo");
            System.out.println("0. Back");
            int choice = readInt("Choose an action: ");

            try {
                switch (choice) {
                    case 1 -> createBooking();
                    case 2 -> listBookings();
                    case 3 -> payBooking();
                    case 4 -> checkIn();
                    case 5 -> checkOut();
                    case 6 -> cancelBooking();
                    case 7 -> markNoShow();
                    case 8 -> { history.undo(); System.out.println("Undo successful."); }
                    case 9 -> { history.redo(); System.out.println("Redo successful."); }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) {
                showError(ex);
            }
            if (!back) pause();
        }
    }

    private void housekeepingMenu() {
        boolean back = false;
        while (!back) {
            header("HOUSEKEEPING MENU");
            System.out.println("1. View Housekeeping Tasks");
            System.out.println("2. Mark Room as Cleaned");
            System.out.println("0. Back");
            int choice = readInt("Choose an action: ");

            try {
                switch (choice) {
                    case 1 -> listTasks();
                    case 2 -> cleanRoom();
                    case 0 -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) {
                showError(ex);
            }
            if (!back) pause();
        }
    }

    private void managerMenu() {
        boolean back = false;
        while (!back) {
            header("MANAGER MENU");
            System.out.println("1. View Monthly Report");
            System.out.println("2. Export Monthly Report");
            System.out.println("3. Change Pricing Policy");
            System.out.println("4. Change Payment Provider");
            System.out.println("5. View Rooms");
            System.out.println("6. View Bookings");
            System.out.println("0. Back");
            int choice = readInt("Choose an action: ");

            try {
                switch (choice) {
                    case 1 -> showMonthlyReport(false);
                    case 2 -> showMonthlyReport(true);
                    case 3 -> changePricingPolicy();
                    case 4 -> changePaymentProvider();
                    case 5 -> listRooms();
                    case 6 -> listBookings();
                    case 0 -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) {
                showError(ex);
            }
            if (!back) pause();
        }
    }

    private void createBooking() {
        header("CREATE BOOKING");
        listRooms();
        String name = readText("Guest name: ");
        String email = readText("Guest email: ");
        String phone = readText("Phone (press Enter if none): ");
        Guest.Membership membership = readMembership();

        int roomNumber = readInt("Room number: ");
        LocalDate checkIn = readDate("Check-in date (YYYY-MM-DD): ");
        LocalDate checkOut = readDate("Check-out date (YYYY-MM-DD): ");
        boolean extraBed = readYesNo("Extra bed? (y/n): ");
        boolean airportPickup = readYesNo("Airport pickup? (y/n): ");
        boolean lateCheckout = readYesNo("Late checkout? (y/n): ");
        String requests = readText("Special requests (optional): ");

        Guest guest = new Guest(UUID.randomUUID().toString(), name, email, phone, membership);
        CreateBookingCommand command = new CreateBookingCommand(hotel, guest, roomNumber, checkIn, checkOut,
                extraBed, airportPickup, lateCheckout, requests);
        history.execute(command);
        Booking booking = command.booking();

        System.out.println("\nBooking created successfully.");
        printBooking(booking);
        System.out.println("Status: " + booking.status() + " (payment is still required)");
    }

    private void payBooking() {
        String id = readText("Booking ID: ");
        hotel.pay(id);
        System.out.println("Payment successful. Booking is now confirmed.");
        findAndPrintBooking(id);
    }

    private void checkIn() {
        String id = readText("Booking ID: ");
        history.execute(new CheckInCommand(hotel, id));
        System.out.println("Check-in completed successfully.");
        findAndPrintBooking(id);
    }

    private void checkOut() {
        String id = readText("Booking ID: ");
        history.execute(new CheckOutCommand(hotel, id));
        System.out.println("Check-out completed. Room is DIRTY and a housekeeping task was created.");
        findAndPrintBooking(id);
    }

    private void cancelBooking() {
        String id = readText("Booking ID: ");
        history.execute(new CancelBookingCommand(hotel, id));
        Money refund = hotel.booking(id).refunded();
        System.out.println("Booking cancelled. Refund amount: " + refund);
        findAndPrintBooking(id);
    }

    private void markNoShow() {
        String id = readText("Booking ID: ");
        hotel.markNoShow(id);
        System.out.println("Booking marked as NO_SHOW.");
        findAndPrintBooking(id);
    }

    private void listBookings() {
        header("BOOKINGS");
        List<Booking> all = hotel.bookings();
        if (all.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        all.forEach(this::printBooking);
    }

    private void listTasks() {
        header("HOUSEKEEPING TASKS");
        List<HouseKeepingTask> all = hotel.tasks();
        if (all.isEmpty()) {
            System.out.println("No housekeeping tasks found.");
            return;
        }
        for (HouseKeepingTask task : all) {
            System.out.printf("Task: %s | Room: %d | Booking: %s | Created: %s | %s%n",
                    task.id(), task.roomNumber(), task.bookingId(), task.createdAt(),
                    task.completed() ? "COMPLETED" : "PENDING");
        }
    }

    private void cleanRoom() {
        int roomNumber = readInt("Room number to clean: ");
        hotel.cleanRoom(roomNumber);
        System.out.println("Room " + roomNumber + " is now AVAILABLE. Related task(s) completed.");
    }

    private void listRooms() {
        header("ROOMS");
        for (Room room : rooms.findAll()) {
            System.out.printf("Room %d | %-7s | %-12s | Nightly rate: %s%n",
                    room.number(), room.type(), room.status(), room.nightlyRate());
        }
    }

    private void showMonthlyReport(boolean export) {
        YearMonth month = YearMonth.parse(readText("Month (YYYY-MM): "));
        String report = reports.monthlyReport(month);
        System.out.println("\n" + report);
        if (export) {
            Path path = Path.of("monthly-report-" + month + ".txt");
            reports.export(month, path);
            System.out.println("Report exported to: " + path.toAbsolutePath());
        }
    }

    private void changePricingPolicy() {
        System.out.println("1. Standard Pricing");
        System.out.println("2. Ramadan Offer");
        int choice = readInt("Select pricing policy: ");
        if (choice == 1) {
            hotel.setPricingPolicy(new StandardPricingPolicy());
            System.out.println("Standard pricing policy activated.");
        } else if (choice == 2) {
            hotel.setPricingPolicy(new RamadanOfferPolicy());
            System.out.println("Ramadan Offer policy activated.");
        } else {
            System.out.println("Invalid policy choice.");
        }
    }

    private void changePaymentProvider() {
        System.out.println("1. PayFast");
        System.out.println("2. GlobalPay");
        int choice = readInt("Select payment provider: ");
        if (choice == 1) {
            payments.use("PAYFAST");
            System.out.println("PayFast is now the active payment provider.");
        } else if (choice == 2) {
            payments.use("GLOBALPAY");
            System.out.println("GlobalPay is now the active payment provider.");
        } else {
            System.out.println("Invalid provider choice.");
        }
    }

    private void runAcceptanceScenarios() {
        header("ACCEPTANCE SCENARIOS");
        scenarios.run();
    }

    private Guest.Membership readMembership() {
        System.out.println("Membership: 1. REGULAR  2. SILVER  3. GOLD");
        while (true) {
            switch (readInt("Select membership: ")) {
                case 1: return Guest.Membership.REGULAR;
                case 2: return Guest.Membership.SILVER;
                case 3: return Guest.Membership.GOLD;
                default: System.out.println("Invalid membership choice.");
            }
        }
    }

    private void findAndPrintBooking(String id) {
        hotel.bookings().stream()
                .filter(b -> b.id().equals(id))
                .findFirst()
                .ifPresent(this::printBooking);
    }

    private void printBooking(Booking booking) {
        System.out.printf("ID: %s | Guest: %s | Room: %d | %s to %s | Status: %s | Total: %s | Refunded: %s%n",
                booking.id(), booking.guest().name(), booking.roomNumber(),
                booking.dates().checkIn(), booking.dates().checkOut(),
                booking.status(), booking.total(), booking.refunded());
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = in.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String value = readText(prompt);
            try {
                return LocalDate.parse(value);
            } catch (RuntimeException ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (value.equalsIgnoreCase("y") || value.equalsIgnoreCase("yes")) return true;
            if (value.equalsIgnoreCase("n") || value.equalsIgnoreCase("no")) return false;
            System.out.println("Please answer y or n.");
        }
    }

    private void showError(RuntimeException ex) {
        System.out.println("\n[ERROR] " + ex.getMessage());
    }

    private void pause() {
        System.out.print("\nPress Enter to continue...");
        in.nextLine();
    }

    private void header(String title) {
        System.out.println("\n==============================================");
        System.out.println("             " + title);
        System.out.println("==============================================");
    }
}
