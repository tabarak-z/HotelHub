package model;

import payment.PaymentProvider;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public final class ConsoleMenu {
    private final HotelSystem system;
    private final AcceptanceScenarioRunner acceptanceRunner;
    private final Scanner input;

    public ConsoleMenu(HotelSystem system, AcceptanceScenarioRunner acceptanceRunner) {
        this(system, acceptanceRunner, new Scanner(System.in));
    }
    ConsoleMenu(HotelSystem system, AcceptanceScenarioRunner acceptanceRunner, Scanner input) {
        this.system = system; this.acceptanceRunner = acceptanceRunner; this.input = input;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== HOTELHUB ==========");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("0. Exit");
            switch (read("Choose role: ")) {
                case "1" -> receptionistMenu();
                case "2" -> housekeepingMenu();
                case "3" -> managerMenu();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("HotelHub closed.");
    }

    private void receptionistMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- RECEPTIONIST ---");
            System.out.println("1. Create booking | 2. Pay booking | 3. Check in | 4. Check out");
            System.out.println("5. Cancel booking | 6. Mark no-show | 7. List bookings");
            System.out.println("8. Undo | 9. Redo | 0. Back");
            try {
                switch (read("Choose action: ")) {
                    case "1" -> createBooking();
                    case "2" -> system.bookingService().pay(findBooking());
                    case "3" -> system.commandHistory().execute(new CheckInCommand(system.bookingService(), findBooking()));
                    case "4" -> system.commandHistory().execute(new CheckOutCommand(system.bookingService(), findBooking()));
                    case "5" -> system.commandHistory().execute(new CancelBookingCommand(system.bookingService(), findBooking()));
                    case "6" -> system.bookingService().markNoShow(findBooking());
                    case "7" -> system.bookings().findAll().forEach(System.out::println);
                    case "8" -> system.commandHistory().undo();
                    case "9" -> system.commandHistory().redo();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) { System.out.println("Operation failed: " + ex.getMessage()); }
        }
    }

    private void createBooking() {
        String name = read("Guest name: ");
        Email email = new Email(read("Guest email: "));
        String phone = read("Phone (leave blank if none): ");
        MembershipLevel membership = MembershipLevel.valueOf(read("Membership (REGULAR/SILVER/GOLD): ").toUpperCase(Locale.ROOT));
        Guest guest = new Guest(name, email, phone, membership);
        int room = Integer.parseInt(read("Room number: "));
        DateRange dates = new DateRange(LocalDate.parse(read("Check-in (YYYY-MM-DD): ")),
                LocalDate.parse(read("Check-out (YYYY-MM-DD): ")));
        Set<BookingExtra> extras = EnumSet.noneOf(BookingExtra.class);
        if (yes("Extra bed? (y/n): ")) extras.add(BookingExtra.EXTRA_BED);
        if (yes("Airport pickup? (y/n): ")) extras.add(BookingExtra.AIRPORT_PICKUP);
        if (yes("Late checkout? (y/n): ")) extras.add(BookingExtra.LATE_CHECKOUT);
        String requests = read("Special requests (optional): ");
        CreateBookingCommand command = new CreateBookingCommand(system.bookingService(), guest, room, dates, extras, requests);
        system.commandHistory().execute(command);
        System.out.println("Booking created: " + command.booking().getId() + " | total=" + command.booking().getTotalPrice());
    }

    private void housekeepingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- HOUSEKEEPING ---");
            System.out.println("1. List tasks | 2. Mark room cleaned | 0. Back");
            try {
                switch (read("Choose action: ")) {
                    case "1" -> system.housekeepingService().listTasks().forEach(System.out::println);
                    case "2" -> system.housekeepingService().markClean(read("Task ID: "));
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) { System.out.println("Operation failed: " + ex.getMessage()); }
        }
    }

    private void managerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- MANAGER ---");
            System.out.println("1. Change pricing policy | 2. Change payment provider");
            System.out.println("3. Monthly report | 4. Run acceptance scenarios | 5. View audit log | 0. Back");
            try {
                switch (read("Choose action: ")) {
                    case "1" -> {
                        system.pricingService().setPolicy(read("Policy (STANDARD/RAMADAN): "));
                        System.out.println("Active pricing policy: " + system.pricingService().activePolicyName());
                    }
                    case "2" -> {
                        system.paymentService().setActiveProvider(PaymentProvider.valueOf(read("Provider (PAYFAST/GLOBALPAY): ").toUpperCase(Locale.ROOT)));
                        System.out.println("Active payment provider: " + system.paymentService().activeProvider());
                    }
                    case "3" -> {
                        MonthlyReport report = system.monthlyReportService().generate(YearMonth.parse(read("Month (YYYY-MM): ")));
                        system.consoleExporter().export(report);
                        system.textFileExporter().export(report);
                    }
                    case "4" -> acceptanceRunner.runAll();
                    case "5" -> system.auditLog().entries().forEach(System.out::println);
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) { System.out.println("Operation failed: " + ex.getMessage()); }
        }
    }

    private Booking findBooking() { return system.bookingService().getBooking(read("Booking ID: ")); }
    private boolean yes(String prompt) { return read(prompt).trim().equalsIgnoreCase("y"); }
    private String read(String prompt) { System.out.print(prompt); return input.nextLine().trim(); }
}
