package service;

import model.*;
import repository.*;
import java.time.*;
import java.nio.file.*;
import java.io.*;
import java.math.*;
import java.util.*;

public final class ReportService {

 private final BookingRepository bookings;
 private final RoomRepository rooms;

 public ReportService(BookingRepository b, RoomRepository r) {
  bookings = b;
  rooms = r;
 }

 public String monthlyReport(YearMonth month) {

  long days = month.lengthOfMonth();

  long roomNights = bookings.findAll().stream()
          .filter(b -> List.of("CONFIRMED", "CHECKED_IN", "CHECKED_OUT").contains(b.status()))
          .mapToLong(b -> {
           LocalDate a = b.dates().checkIn().isBefore(month.atDay(1))
                   ? month.atDay(1)
                   : b.dates().checkIn();

           LocalDate end = b.dates().checkOut().isAfter(month.atEndOfMonth().plusDays(1))
                   ? month.atEndOfMonth().plusDays(1)
                   : b.dates().checkOut();

           return a.isBefore(end)
                   ? java.time.temporal.ChronoUnit.DAYS.between(a, end)
                   : 0;
          }).sum();

  BigDecimal denom = BigDecimal.valueOf(rooms.findAll().size() * days);

  BigDecimal occupancy = denom.signum() == 0
          ? BigDecimal.ZERO
          : BigDecimal.valueOf(roomNights)
          .multiply(new BigDecimal("100"))
          .divide(denom, 2, RoundingMode.HALF_UP);

  BigDecimal revenue = bookings.findAll().stream()
          .filter(b -> List.of("CONFIRMED", "CHECKED_IN", "CHECKED_OUT").contains(b.status())
                  && YearMonth.from(b.dates().checkIn()).equals(month))
          .map(b -> b.total().amount().subtract(b.refunded().amount()))
          .reduce(BigDecimal.ZERO, BigDecimal::add);

  return "Report " + month
          + "\nOccupancy: " + occupancy + "%"
          + "\nRevenue: " + revenue.setScale(2, RoundingMode.HALF_UP);
 }

 public void export(YearMonth m, Path p) {
  try {
   Files.writeString(p, monthlyReport(m));
  } catch (IOException e) {
   throw new RuntimeException(e);
  }
 }
}