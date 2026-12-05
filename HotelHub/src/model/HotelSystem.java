package model;

import payment.PaymentService;
import pricing.PricingService;
import room.RoomRepository;

public final class HotelSystem {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final HousekeepingTaskRepository tasks;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final PricingService pricingService;
    private final HousekeepingService housekeepingService;
    private final MonthlyReportService monthlyReportService;
    private final CommandHistory commandHistory;
    private final AuditLogObserver auditLog;
    private final EmailNotificationObserver emailObserver;
    private final SmsNotificationObserver smsObserver;
    private final ReportExporter consoleExporter;
    private final ReportExporter textFileExporter;

    public HotelSystem(RoomRepository rooms, BookingRepository bookings, HousekeepingTaskRepository tasks,
                       BookingService bookingService, PaymentService paymentService, PricingService pricingService,
                       HousekeepingService housekeepingService, MonthlyReportService monthlyReportService,
                       CommandHistory commandHistory, AuditLogObserver auditLog,
                       EmailNotificationObserver emailObserver, SmsNotificationObserver smsObserver,
                       ReportExporter consoleExporter, ReportExporter textFileExporter) {
        this.rooms = rooms; this.bookings = bookings; this.tasks = tasks;
        this.bookingService = bookingService; this.paymentService = paymentService;
        this.pricingService = pricingService; this.housekeepingService = housekeepingService;
        this.monthlyReportService = monthlyReportService; this.commandHistory = commandHistory;
        this.auditLog = auditLog; this.emailObserver = emailObserver; this.smsObserver = smsObserver;
        this.consoleExporter = consoleExporter; this.textFileExporter = textFileExporter;
    }
    public RoomRepository rooms() { return rooms; }
    public BookingRepository bookings() { return bookings; }
    public HousekeepingTaskRepository tasks() { return tasks; }
    public BookingService bookingService() { return bookingService; }
    public PaymentService paymentService() { return paymentService; }
    public PricingService pricingService() { return pricingService; }
    public HousekeepingService housekeepingService() { return housekeepingService; }
    public MonthlyReportService monthlyReportService() { return monthlyReportService; }
    public CommandHistory commandHistory() { return commandHistory; }
    public AuditLogObserver auditLog() { return auditLog; }
    public EmailNotificationObserver emailObserver() { return emailObserver; }
    public SmsNotificationObserver smsObserver() { return smsObserver; }
    public ReportExporter consoleExporter() { return consoleExporter; }
    public ReportExporter textFileExporter() { return textFileExporter; }
}