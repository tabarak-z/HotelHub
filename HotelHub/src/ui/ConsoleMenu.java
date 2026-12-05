package ui;

import service.*;
import model.*;
import java.time.*;
import java.util.*;

public final class ConsoleMenu {
    private final HotelService hotel;
    private final ReportService reports;
    private final Scanner in = new Scanner(System.in);

    public ConsoleMenu(HotelService h, ReportService r) {
        hotel = h;
        reports = r;
    }
    public void run() {
        System.out.println("HotelHub console ready. Roles: Receptionist, Housekeeping, Manager");
        System.out.println("Use the service API through Main demo; menu options: 1 list bookings, 2 monthly report, 0 exit");

        while (true) {
            System.out.print("> ");
            String s = in.nextLine().trim();

            if (s.equals("0")) break;

            if (s.equals("1")) {
                hotel.bookings().forEach(b ->
                        System.out.println(b.id() + " " + b.status()
                                + " room=" + b.roomNumber() + " total=" + b.total())
                );
            } else if (s.equals("2")) {
                System.out.print("Month (YYYY-MM): ");
                System.out.println(reports.monthlyReport(
                        YearMonth.parse(in.nextLine().trim())
                ));
            } else {
                System.out.println("Unknown option");
            }
        }
    }
}
