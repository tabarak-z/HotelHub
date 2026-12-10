package ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.List;
import java.util.Map;
import com.thirdparty.*;
import command.CommandHistory;
import notification.*;
import payment.*;
import pricing.*;
import repository.*;
import room.*;
import service.*;

public final class Main {

    public static void main(String[] args) {
        Path path = Path.of("rooms.txt");
        if (!Files.exists(path)) path = Path.of("HotelHub", "rooms.txt");
        if (!Files.exists(path)) path = Path.of("src", "main", "resources", "rooms.txt");

        RoomLoader loader = new RoomLoader(Map.of(
                "SINGLE", new SingleRoomFactory(),
                "DOUBLE", new DoubleRoomFactory(),
                "SUITE", new SuiteRoomFactory()));

        final Path roomsPath = path;

        AcceptanceScenarioRunner scenarios = new AcceptanceScenarioRunner(date ->
                createContext(
                        loader.load(roomsPath),
                        Clock.fixed(date.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)));

        if (List.of(args).contains("--acceptance")) {
            scenarios.run();
            return;
        }

        AcceptanceScenarioRunner.Context context =
                createContext(loader.load(roomsPath), Clock.systemDefaultZone());

        context.payments().use(System.getProperty("hotelhub.paymentProvider", "PAYFAST"));

        new ConsoleMenu(
                context.hotel(),
                context.reports(),
                context.payments(),
                context.rooms(),
                context.history(),
                scenarios).run();
    }

    private static AcceptanceScenarioRunner.Context createContext(List<Room> loaded, Clock clock) {
        RoomRepository rooms = new InMemoryRoomRepository(loaded);
        BookingRepository bookings = new InMemoryBookingRepository();
        HousekeepingTaskRepository tasks = new InMemoryHousekeepingTaskRepository();

        PaymentService payments = new PaymentService(
                List.of(
                        new PayFastAdapter(new PayFastClient(), "demo-key"),
                        new GlobalPayAdapter(new GlobalPayGateway(), "demo-token")),
                "PAYFAST");

        BookingEventPublisher publisher = new BookingEventPublisher();
        AuditLogger audit = new AuditLogger(clock);

        publisher.subscribe(new EmailNotifier());
        publisher.subscribe(new SmsNotifier());
        publisher.subscribe(new HousekeepingNotifier());
        publisher.subscribe(audit);

        HotelServiceImpl hotel = new HotelServiceImpl(
                bookings,
                rooms,
                tasks,
                payments,
                new StandardPricingPolicy(),
                new StandardRefundPolicy(),
                publisher,
                clock);

        return new AcceptanceScenarioRunner.Context(
                hotel,
                new ReportService(bookings, rooms),
                payments,
                rooms,
                new CommandHistory(audit::logCommand));
    }
}