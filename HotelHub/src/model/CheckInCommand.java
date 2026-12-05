package model;

public final class CheckInCommand implements Command {
    private final BookingService service;
    private final Booking booking;
    public CheckInCommand(BookingService service, Booking booking) { this.service = service; this.booking = booking; }
    @Override public void execute() { service.checkIn(booking); }
    @Override public void undo() { service.undoCheckIn(booking); }
    @Override public String description() { return "Check in " + booking.getId(); }
}
