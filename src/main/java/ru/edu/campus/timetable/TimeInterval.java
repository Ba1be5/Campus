package ru.edu.campus.timetable;

import java.time.LocalTime;
import java.util.Objects;


public record TimeInterval(LocalTime start, LocalTime end) {
    public TimeInterval {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!start.isBefore(end)) throw new IllegalArgumentException("Start must be before end");
    }

    public boolean overlaps(LocalTime otherStart, LocalTime otherEnd) {
        return start.isBefore(otherEnd) && otherStart.isBefore(end);
    }
}
