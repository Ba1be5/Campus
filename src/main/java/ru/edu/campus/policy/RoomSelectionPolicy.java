package ru.edu.campus.policy;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;


@FunctionalInterface
public interface RoomSelectionPolicy {
    boolean suits(Room room, BookingRequest request);
}
