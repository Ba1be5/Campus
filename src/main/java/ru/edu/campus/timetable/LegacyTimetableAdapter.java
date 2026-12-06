package ru.edu.campus.timetable;

import ru.edu.campus.external.LegacyTimetableApi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;


public final class LegacyTimetableAdapter implements TimetableSource {
    private final Function<String, Map<String, String>> loader;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this(Objects.requireNonNull(api, "api")::loadBusyHours);
    }

    
    public LegacyTimetableAdapter(Function<String, Map<String, String>> loader) {
        this.loader = Objects.requireNonNull(loader, "loader");
    }

    @Override
    public List<TimeInterval> busyIntervals(String roomId, LocalDate date) {
        Map<String, String> busy = loader.apply(date.toString());
        String text = busy.getOrDefault(roomId, "");
        List<TimeInterval> result = new ArrayList<>();
        if (text.isBlank()) return result;
        for (String raw : text.split(";")) {
            result.add(parse(roomId, raw.trim()));
        }
        return result;
    }

    private static TimeInterval parse(String roomId, String raw) {
        String[] parts = raw.split("-");
        if (parts.length != 2) {
            throw new IllegalStateException("Bad legacy interval '" + raw + "' for room " + roomId);
        }
        try {
            return new TimeInterval(LocalTime.parse(parts[0].trim()), LocalTime.parse(parts[1].trim()));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalStateException("Bad legacy interval '" + raw + "' for room " + roomId, e);
        }
    }
}
