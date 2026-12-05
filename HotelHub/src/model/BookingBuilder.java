package model;

import error.InvalidBookingException;
import room.Room;
import java.util.*;

public final class BookingBuilder {
    private Guest guest;
    private Room room;
    private DateRange dates;
    private final Set<BookingExtra> extras = EnumSet.noneOf(BookingExtra.class);
    private String specialRequests = "";

    public BookingBuilder guest(Guest guest) { this.guest = guest; return this; }
    public BookingBuilder room(Room room) { this.room = room; return this; }
    public BookingBuilder dates(DateRange dates) { this.dates = dates; return this; }
    public BookingBuilder addExtra(BookingExtra extra) { extras.add(extra); return this; }
    public BookingBuilder extras(Set<BookingExtra> values) { extras.clear(); extras.addAll(values); return this; }
    public BookingBuilder specialRequests(String value) { this.specialRequests = value == null ? "" : value; return this; }

    public Booking build(Money totalPrice) {
        if (guest == null || room == null || dates == null || totalPrice == null)
            throw new InvalidBookingException("guest, room, dates and calculated price are required");
        return new Booking(UUID.randomUUID().toString(), guest, room, dates, extras, specialRequests, totalPrice);
    }
}