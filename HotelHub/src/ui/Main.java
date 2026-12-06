package ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import notification.*;
import payment.*;
import pricing.StandardPricingPolicy;
import pricing.StandardRefundPolicy;
import repository.*;
import room.*;
import service.*;

public final class Main {

    public static void main(String[] args) {
        Path roomsPath = Path.of("rooms.txt");
        if (!Files.exists(roomsPath)) {
            roomsPath = Path.of("HotelHub", "rooms.txt");
        }
        if (!Files.exists(roomsPath)) {
            roomsPath = Path.of("src", "main", "resources", "rooms.txt");
        }

        Map<String, RoomFactory> roomFactories = Map.of(
                "SINGLE", new SingleRoomFactory(),
                "DOUBLE", new DoubleRoomFactory(),
                "SUITE", new SuiteRoomFactory()
        );

        List<Room> loaded = new RoomLoader(roomFactories).load(roomsPath);
        RoomRepository roomRepository = new InMemoryRoomRepository(loaded);
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        HousekeepingTaskRepository taskRepository = new InMemoryHousekeepingTaskRepository();

        PaymentService payments = new PaymentService(
                List.of(
                        new PayFastAdapter(new PayFastClient(), "demo-key"),
                        new GlobalPayAdapter(new GlobalPayGateway(), "demo-token")
                ),
                "PAYFAST"
        );

        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new EmailNotifier());
        publisher.subscribe(new SmsNotifier());
        publisher.subscribe(new HousekeepingNotifier());
        publisher.subscribe(new AuditLogger());

        HotelServiceImpl hotel = new HotelServiceImpl(
                bookingRepository,
                roomRepository,
                taskRepository,
                payments,
                new StandardPricingPolicy(),
                new StandardRefundPolicy(),
                publisher,
                Clock.systemDefaultZone()
        );

        ReportService reports = new ReportService(bookingRepository, roomRepository);

        if (List.of(args).contains("--acceptance")) {
            new AcceptanceScenarioRunner().run();
            return;
        }


        new ConsoleMenu(hotel, reports, payments, roomRepository).run();
    }
}
