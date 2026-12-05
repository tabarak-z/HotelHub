package model;

import java.util.Set;

public final class CreateBookingCommand implements Command {
    private final BookingService service;
    private final Guest guest;
    private final int roomNumber;
    private final DateRange dates;
    private final Set<BookingExtra> extras;
    private final String specialRequests;
    private Booking booking;

    public CreateBookingCommand(BookingService service, Guest guest, int roomNumber, DateRange dates,
                                Set<BookingExtra> extras, String specialRequests) {
        this.service = service; this.guest = guest; this.roomNumber = roomNumber;
        this.dates = dates; this.extras = Set.copyOf(extras); this.specialRequests = specialRequests;
    }
    @Override public void execute() {
        if (booking == null) booking = service.createBooking(guest, roomNumber, dates, extras, specialRequests);
        else service.redoCreate(booking);
    }
    @Override public void undo() { service.undoCreate(booking); }
    @Override public void redo() { service.redoCreate(booking); }
    @Override public String description() { return "Create booking" + (booking == null ? "" : " " + booking.getId()); }
    public Booking booking() { return booking; }
}