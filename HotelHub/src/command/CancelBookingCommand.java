package command;

import model.Booking;
import service.HotelServiceImpl;
import state.BookingState;

public final class CancelBookingCommand implements Command {
    private final HotelServiceImpl hotel;
    private final String id;
    private BookingState previous, executed;

    public CancelBookingCommand(HotelServiceImpl hotel, String id) {
        this.hotel = hotel;
        this.id = id;
    }
    public void execute() {
        Booking b = hotel.booking(id);
        previous = b.state();
        hotel.cancel(id);
        executed = b.state();
    }
    public void undo() { hotel.undoCancellation(id, executed, previous); }
}