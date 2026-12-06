package command;

import model.Booking;
import service.HotelServiceImpl;
import state.BookingState;

public final class CheckInCommand implements Command {
    private final HotelServiceImpl hotel;
    private final String id;
    private BookingState previous, executed;

    public CheckInCommand(HotelServiceImpl hotel, String id) {
        this.hotel = hotel;
        this.id = id;
    }
    public void execute() {
        Booking b = hotel.booking(id);
        previous = b.state();
        hotel.checkIn(id);
        executed = b.state();
    }
    public void undo() { hotel.undoCheckIn(id, executed, previous); }
}
