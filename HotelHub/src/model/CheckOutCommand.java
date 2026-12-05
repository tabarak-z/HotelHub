package model;

public final class CheckOutCommand implements Command {
    private final BookingService service;
    private final Booking booking;
    public CheckOutCommand(BookingService service, Booking booking) { this.service = service; this.booking = booking; }
    @Override public void execute() { service.checkOut(booking); }
    @Override public void undo() { service.undoCheckOut(booking); }
    @Override public String description() { return "Check out " + booking.getId(); }
}