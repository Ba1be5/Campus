package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.ModernTimetableAdapter;
import ru.edu.campus.timetable.TimeInterval;
import ru.edu.campus.timetable.TimetableSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Этап 3: два источника расписания за одним контрактом TimetableSource (Adapter). */
class TimetableSourceTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);

    private final TimetableSource legacy = new LegacyTimetableAdapter(new LegacyTimetableApi());
    private final TimetableSource modern = new ModernTimetableAdapter(new ModernTimetableApi());

    private BookingRequest request(EventType type, int attendees, String start, String end) {
        return new BookingRequest(type, attendees, day,
            LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    private String roomFor(TimetableSource source, BookingRequest request) {
        return new BookingService(DemoData.rooms(), source).book(request).room().id();
    }

    @Test
    void bothAdaptersReturnSameBusyIntervals() {
        for (String roomId : List.of("A101", "A102", "E201", "B201", "D401", "C301")) {
            assertEquals(legacy.busyIntervals(roomId, day), modern.busyIntervals(roomId, day), roomId);
        }
        assertEquals(List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(10, 30))),
            modern.busyIntervals("A101", day));
        assertTrue(modern.busyIntervals("A101", day.plusDays(1)).isEmpty());
    }

    @Test
    void bothSourcesGiveSameRoomForSameRequests() {
        List<BookingRequest> scenarios = List.of(
            request(EventType.LECTURE, 25, "11:00", "12:00"),   // A101
            request(EventType.EXAM, 21, "11:00", "12:00"),      // D401
            request(EventType.LAB, 16, "12:00", "13:00"),       // B201
            request(EventType.HYBRID, 25, "11:00", "12:00"),    // A101
            request(EventType.HYBRID, 25, "09:30", "10:00"),    // E201
            request(EventType.LECTURE, 25, "10:30", "11:00"));  // A101, граница не конфликтует
        for (BookingRequest scenario : scenarios) {
            assertEquals(roomFor(legacy, scenario), roomFor(modern, scenario), scenario.toString());
        }
    }

    @Test
    void modernSourceRespectsExternalBusySlotAndExistingBooking() {
        BookingService service = new BookingService(DemoData.rooms(), modern);
        assertEquals("E201", service.book(request(EventType.LECTURE, 25, "09:30", "10:00")).room().id());
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
        assertEquals("E201", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void conflictDetectionIsHalfOpenForBothSources() {
        for (TimetableSource source : List.of(legacy, modern)) {
            assertEquals("A101", roomFor(source, request(EventType.LECTURE, 25, "10:30", "11:00")));
            assertEquals("E201", roomFor(source, request(EventType.LECTURE, 25, "10:00", "10:31")));
        }
    }

    @Test
    void bookingServiceWorksWithAnyTimetableSourceImplementation() {
        TimetableSource fake = (roomId, date) -> roomId.equals("A101")
            ? List.of(new TimeInterval(LocalTime.of(0, 0), LocalTime.of(23, 59))) : List.of();
        assertEquals("E201", roomFor(fake, request(EventType.LECTURE, 25, "11:00", "12:00")));
    }

    @Test
    void legacyAdapterParsesMultipleIntervalsAndReportsMalformedOnes() {
        var multi = new LegacyTimetableAdapter(d -> Map.of("A101", "09:00-10:00; 13:00-14:30"));
        assertEquals(List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(10, 0)),
                             new TimeInterval(LocalTime.of(13, 0), LocalTime.of(14, 30))),
            multi.busyIntervals("A101", day));

        var broken = new LegacyTimetableAdapter(d -> Map.of("A101", "9 o'clock"));
        IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> broken.busyIntervals("A101", day));
        assertTrue(e.getMessage().contains("A101"));
    }
}
