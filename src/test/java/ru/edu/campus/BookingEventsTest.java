package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.events.AuditLogListener;
import ru.edu.campus.events.BookingEvent;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.policy.RoomSelectionPolicies;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.timetable.ModernTimetableAdapter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Дополнительное задание: независимые подписчики на создание и отмену брони (Observer). */
class BookingEventsTest {
    private final BookingRequest lecture = new BookingRequest(EventType.LECTURE, 25,
        LocalDate.of(2026, 12, 1), LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova");

    @Test
    void independentListenersReceiveCreatedAndCancelledEvents() {
        AuditLogListener audit = new AuditLogListener();
        List<String> inbox = new ArrayList<>();   // «второй» подписчик — просто лямбда
        BookingService service = new BookingService(DemoData.rooms(),
            new ModernTimetableAdapter(new ModernTimetableApi()), RoomSelectionPolicies.defaults(),
            List.of(audit, e -> inbox.add(e.getClass().getSimpleName() + ":" + e.booking().id())));

        long id = service.book(lecture).id();
        assertTrue(service.cancel(id));

        assertEquals(List.of("CREATED booking#1 room=A101", "CANCELLED booking#1 room=A101"), audit.entries());
        assertEquals(List.of("Created:1", "Cancelled:1"), inbox);
    }

    @Test
    void failedBookingAndUnknownCancelPublishNothing() {
        List<BookingEvent> seen = new ArrayList<>();
        BookingService service = new BookingService(DemoData.rooms(),
            new ModernTimetableAdapter(new ModernTimetableApi()), RoomSelectionPolicies.defaults(),
            List.of(seen::add));

        assertFalse(service.cancel(999));
        assertThrows(IllegalStateException.class, () -> service.book(new BookingRequest(
            EventType.EXAM, 100, lecture.date(), lecture.start(), lecture.end(), "X")));
        assertTrue(seen.isEmpty());
    }
}
