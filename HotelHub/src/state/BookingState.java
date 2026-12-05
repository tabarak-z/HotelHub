package state;

import model.Booking;

public interface BookingState {

    String name();

    default void pay(Booking b) {
        throw new error.InvalidStateTransitionException(
                "Cannot pay booking in " + name()
        );
    }

    default void checkIn(Booking b) {
        throw new error.InvalidStateTransitionException(
                "Cannot check in booking in " + name()
        );
    }

    default void checkOut(Booking b) {
        throw new error.InvalidStateTransitionException(
                "Cannot check out booking in " + name()
        );
    }

    default void cancel(Booking b) {
        throw new error.InvalidStateTransitionException(
                "Cannot cancel booking in " + name()
        );
    }

    default void noShow(Booking b) {
        throw new error.InvalidStateTransitionException(
                "Cannot mark no-show in " + name()
        );
    }
}
