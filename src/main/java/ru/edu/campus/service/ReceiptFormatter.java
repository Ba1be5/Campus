package ru.edu.campus.service;

import ru.edu.campus.model.Booking;


public final class ReceiptFormatter {
    public String format(Booking booking) {
        return "Booking #" + booking.id() + " | Room " + booking.room().id()
            + " | " + booking.request().start() + "-" + booking.request().end();
    }
}
