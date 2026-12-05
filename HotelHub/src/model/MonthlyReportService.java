package model;

import room.RoomRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Set;

public final class MonthlyReportService {
    private static final Set<BookingStatus> OCCUPANCY_STATUSES = Set.of(
            BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.CHECKED_OUT);
    private static final Set<BookingStatus> REVENUE_STATUSES = Set.of(
            BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.CHECKED_OUT);
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    public MonthlyReportService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings; this.rooms = rooms;
    }
    public MonthlyReport generate(YearMonth month) {
        long roomNights = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (Booking booking : bookings.findAll()) {
            if (OCCUPANCY_STATUSES.contains(booking.getStatus()))
                roomNights += booking.getDates().overlapNights(month.atDay(1), month.plusMonths(1).atDay(1));
            boolean paidCancellation = booking.getStatus() == BookingStatus.CANCELLED && booking.isPaid();
            if (month.equals(YearMonth.from(booking.getDates().checkIn())) &&
                    (REVENUE_STATUSES.contains(booking.getStatus()) || paidCancellation)) {
                revenue = revenue.add(booking.getTotalPrice().amount()).subtract(booking.getRefundTotal().amount());
            }
        }
        long capacity = (long) rooms.findAll().size() * month.lengthOfMonth();
        BigDecimal occupancy = capacity == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(roomNights).multiply(new BigDecimal("100"))
                        .divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP);
        return new MonthlyReport(month, occupancy, roomNights, Money.of(revenue));
    }
}