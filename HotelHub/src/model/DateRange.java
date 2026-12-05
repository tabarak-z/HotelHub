package model;

import error.InvalidBookingException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public DateRange {
        Objects.requireNonNull(checkIn, "check-in date");
        Objects.requireNonNull(checkOut, "check-out date");
        if (!checkOut.isAfter(checkIn)) throw new InvalidBookingException("check-out must be after check-in");
    }
    public long nights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }
    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }
    public long overlapNights(LocalDate periodStart, LocalDate periodEnd) {
        LocalDate start = checkIn.isAfter(periodStart) ? checkIn : periodStart;
        LocalDate end = checkOut.isBefore(periodEnd) ? checkOut : periodEnd;
        return end.isAfter(start) ? ChronoUnit.DAYS.between(start, end) : 0;
    }
}