package command;

import model.Booking;
import service.HotelServiceImpl;
import state.BookingState;

public final class CheckOutCommand implements Command {
    private final HotelServiceImpl hotel;
    private final String id;
    private BookingState previous, executed;

    public CheckOutCommand(HotelServiceImpl hotel, String id) {
        this.hotel = hotel;
        this.id = id;
    }
    public void execute() {
        Booking b = hotel.booking(id);
        previous = b.state();
        hotel.checkOut(id);
        executed = b.state();
    }
    public void undo() { hotel.undoCheckOut(id, executed, previous); }
}