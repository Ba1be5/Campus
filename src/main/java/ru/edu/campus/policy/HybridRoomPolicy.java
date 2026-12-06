package ru.edu.campus.policy;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;


public final class HybridRoomPolicy implements RoomSelectionPolicy {
    @Override
    public boolean suits(Room room, BookingRequest request) {
        return room.type() != RoomType.COMPUTER_LAB
            && room.projector()
            && room.videoSystem()
            && room.capacity() >= request.attendees();
    }
}
