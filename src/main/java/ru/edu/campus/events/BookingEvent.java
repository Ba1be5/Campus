package ru.edu.campus.events;

import ru.edu.campus.model.Booking;


public sealed interface BookingEvent {
    Booking booking();

    record Created(Booking booking) implements BookingEvent { }

    record Cancelled(Booking booking) implements BookingEvent { }
}
