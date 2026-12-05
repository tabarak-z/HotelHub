package model;

import java.util.*;

public final class InMemoryBookingRepository implements BookingRepository {
    private static final Set<BookingStatus> INACTIVE = Set.of(BookingStatus.CANCELLED, BookingStatus.NO_SHOW);
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    @Override public void save(Booking booking) { bookings.put(booking.getId(), Objects.requireNonNull(booking)); }
    @Override public Optional<Booking> findById(String id) { return Optional.ofNullable(bookings.get(id)); }
    @Override public List<Booking> findAll() { return List.copyOf(bookings.values()); }
    @Override public void delete(String id) { bookings.remove(id); }
    @Override public boolean existsOverlapping(int roomNumber, DateRange dates) {
        return bookings.values().stream().filter(b -> b.getRoom().getNumber() == roomNumber)
                .filter(b -> !INACTIVE.contains(b.getStatus())).anyMatch(b -> b.getDates().overlaps(dates));
    }
}
