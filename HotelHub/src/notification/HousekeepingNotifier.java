
package notification;

public final class HousekeepingNotifier implements BookingListener {

    @Override
    public void onBookingEvent(BookingEvent e) {
        if (e.action().equals("CHECKED_OUT")) {
            System.out.println("[HOUSEKEEPING] Room "
                    + e.booking().roomNumber()
                    + " needs cleaning");
        }
    }
}
