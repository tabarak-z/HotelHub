
package ui;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import room.*;
import repository.*;
import payment.*;
import pricing.*;
import notification.*;
import service.*;
import com.thirdparty.*;
import model.*;

public final class Main {

    public static void main(String[] args) {

        Path roomsPath = Path.of("rooms.txt");

        if (!Files.exists(roomsPath)) {
            roomsPath = Path.of("src/main/resources/rooms.txt");
        }

        Map<String, RoomFactory> roomFactories = Map.of(
                "SINGLE", new SingleRoomFactory(),
                "DOUBLE", new DoubleRoomFactory(),
                "SUITE", new SuiteRoomFactory()
        );

        List<Room> loaded = new RoomLoader(roomFactories).load(roomsPath);
        RoomRepository rr = new InMemoryRoomRepository(loaded);
        BookingRepository br = new InMemoryBookingRepository();
        HousekeepingTaskRepository tr = new InMemoryHousekeepingTaskRepository();

        PaymentService ps = new PaymentService(
                List.of(
                        new PayFastAdapter(new PayFastClient(), "demo-key"),
                        new GlobalPayAdapter(new GlobalPayGateway(), "demo-token")
                ),
                "PAYFAST"   );
        BookingEventPublisher pub = new BookingEventPublisher();
        pub.subscribe(new EmailNotifier());
        pub.subscribe(new SmsNotifier());
        pub.subscribe(new HousekeepingNotifier());
        pub.subscribe(new AuditLogger());

        HotelServiceImpl hs = new HotelServiceImpl(br, rr, tr, ps, new StandardPricingPolicy(), new StandardRefundPolicy(), pub,
                Clock.systemDefaultZone() );


        ReportService report = new ReportService(br, rr);

        if (Arrays.asList(args).contains("--acceptance")) {
            new AcceptanceScenarioRunner().run();
            return;
        }

        if (Arrays.asList(args).contains("--menu")) {
            new ConsoleMenu(hs, report).run();
            return;}
        System.out.println("HotelHub initialized: " + loaded.size() + " rooms. Run with --menu for console menu.");
        Guest g = new Guest("demo-guest", "Demo Guest", "demo@example.com", null, Guest.Membership.REGULAR);
        System.out.println("Sample booking total: " + hs.bookRoom(g, 101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13), false, false, false, "").total());
    }
}

