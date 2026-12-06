package ru.edu.campus.policy;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;


public final class ExamRoomPolicy implements RoomSelectionPolicy {
    @Override
    public boolean suits(Room room, BookingRequest request) {
        return room.type() == RoomType.LECTURE_HALL
            && room.capacity() >= request.attendees() * 2L;
    }
}
