package model;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;
import payment.PaymentProvider;
import payment.PaymentService;
import pricing.BasePriceCalculator;
import pricing.GoldRefundPolicy;
import pricing.PricingService;
import pricing.RamadanOfferPolicy;
import pricing.RefundService;
import pricing.StandardPricingPolicy;
import pricing.StandardRefundPolicy;
import room.DoubleRoomFactory;
import room.InMemoryRoomRepository;
import room.RoomFactory;
import room.RoomLoader;
import room.RoomRepository;
import room.SingleRoomFactory;
import room.SuiteRoomFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.function.Function;


public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Path roomsFile = locateRoomsFile();
        Clock liveClock = Clock.systemDefaultZone();
        HotelSystem system = buildSystem(liveClock, roomsFile);
        Function<LocalDate, HotelSystem> acceptanceSystems = date -> {
            ZoneId zone = liveClock.getZone();
            Clock fixed = Clock.fixed(date.atStartOfDay(zone).toInstant(), zone);
            return buildSystem(fixed, roomsFile);
        };
        AcceptanceScenarioRunner runner = new AcceptanceScenarioRunner(acceptanceSystems);
        new ConsoleMenu(system, runner).run();
    }

    private static Path locateRoomsFile() {
        Path direct = Path.of("rooms.txt");
        if (Files.exists(direct)) return direct;
        Path nested = Path.of("HotelHub", "rooms.txt");
        if (Files.exists(nested)) return nested;
        Path parent = Path.of("..", "HotelHub", "rooms.txt");
        if (Files.exists(parent)) return parent;
        throw new IllegalStateException("rooms.txt was not found. Run the application from the HotelHub project folder.");
    }

    private static HotelSystem buildSystem(Clock clock, Path roomsFile) {

        RoomRepository roomRepository = new InMemoryRoomRepository();
        Map<String, RoomFactory> roomFactories = Map.of(
                "SINGLE", new SingleRoomFactory(),
                "DOUBLE", new DoubleRoomFactory(),
                "SUITE", new SuiteRoomFactory());
        new RoomLoader(roomFactories).load(roomsFile, roomRepository);
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        HousekeepingTaskRepository taskRepository = new InMemoryHousekeepingTaskRepository();


        BookingEventPublisher publisher = new BookingEventPublisher();
        EmailNotificationObserver emailObserver = new EmailNotificationObserver();
        SmsNotificationObserver smsObserver = new SmsNotificationObserver();
        AuditLogObserver auditLog = new AuditLogObserver();
        publisher.subscribe(emailObserver);
        publisher.subscribe(smsObserver);
        publisher.subscribe(new HousekeepingNotificationObserver(taskRepository, clock));
        publisher.subscribe(auditLog);


        PricingService pricingService = new PricingService(new BasePriceCalculator(),
                new StandardPricingPolicy(), new RamadanOfferPolicy());
        PaymentService paymentService = new PaymentService(Map.of(
                PaymentProvider.PAYFAST, new PayFastAdapter(new PayFastClient(), "HOTEL-MERCHANT-KEY"),
                PaymentProvider.GLOBALPAY, new GlobalPayAdapter(new GlobalPayGateway(), "HOTEL-API-TOKEN")),
                PaymentProvider.PAYFAST);
        RefundService refundService = new RefundService(new StandardRefundPolicy(), new GoldRefundPolicy());


        BookingService bookingService = new BookingService(bookingRepository, roomRepository, pricingService,
                paymentService, refundService, publisher, clock);
        HousekeepingService housekeepingService = new HousekeepingService(taskRepository, roomRepository);
        MonthlyReportService monthlyReportService = new MonthlyReportService(bookingRepository, roomRepository);
        CommandHistory commandHistory = new CommandHistory(auditLog);
        return new HotelSystem(roomRepository, bookingRepository, taskRepository, bookingService,
                paymentService, pricingService, housekeepingService, monthlyReportService, commandHistory,
                auditLog, emailObserver, smsObserver, new ConsoleReportExporter(), new TextFileReportExporter(Path.of("reports")));
    }
}
