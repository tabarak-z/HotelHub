package command;

import model.*;
import service.HotelServiceImpl;
import java.time.LocalDate;

public final class CreateBookingCommand implements Command {
    private final HotelServiceImpl hotel;
    private final Guest guest;
    private final int room;
    private final LocalDate in, out;
    private final boolean bed, pickup, late;
    private final String requests;
    private Booking booking;

    public CreateBookingCommand(HotelServiceImpl hotel, Guest guest, int room, LocalDate in, LocalDate out,
                                boolean bed, boolean pickup, boolean late, String requests) {
        this.hotel = hotel; this.guest = guest; this.room = room; this.in = in; this.out = out;
        this.bed = bed; this.pickup = pickup; this.late = late; this.requests = requests;
    }
    public void execute() {
        if (booking == null) booking = hotel.bookRoom(guest, room, in, out, bed, pickup, late, requests);
        else hotel.redoCreation(booking);
    }
    public void undo() { hotel.undoCreation(booking); }
    public Booking booking() { return booking; }
}
