package ru.edu.campus.timetable;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;


public final class ModernTimetableAdapter implements TimetableSource {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Override
    public List<TimeInterval> busyIntervals(String roomId, LocalDate date) {
        return api.occupiedSlots(date).stream()
            .filter(slot -> slot.roomId().equals(roomId) && slot.date().equals(date))
            .map(ModernTimetableAdapter::toInterval)
            .toList();
    }

    private static TimeInterval toInterval(ScheduleSlot slot) {
        return new TimeInterval(slot.start(), slot.end());
    }
}
