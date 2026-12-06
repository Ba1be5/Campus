package ru.edu.campus.events;


@FunctionalInterface
public interface BookingListener {
    void onEvent(BookingEvent event);
}
