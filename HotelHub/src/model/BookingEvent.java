package model;

import java.time.LocalDateTime;

public record BookingEvent(Booking booking, BookingEventType type, LocalDateTime occurredAt) { }
