package model;

public final class CancelBookingCommand implements Command {
    private final BookingService service;
    private final Booking booking;
    public CancelBookingCommand(BookingService service, Booking booking) { this.service = service; this.booking = booking; }
    @Override public void execute() { service.cancelBooking(booking); }
    @Override public void undo() { service.undoCancellation(booking); }
    @Override public String description() { return "Cancel booking " + booking.getId(); }
}
