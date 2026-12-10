package service;

import model.*;
import java.time.*;
import java.util.*;

public interface HotelService {

    Booking bookRoom(Guest guest, int room, LocalDate in, LocalDate out,
                     boolean bed, boolean pickup, boolean late, String requests);
    void pay(String bookingId);

    void checkIn(String bookingId);

    void checkOut(String bookingId);

    Money cancel(String bookingId);

    void markNoShow(String bookingId);

    void cleanRoom(int roomNumber);

    List<Booking> bookings();

}
