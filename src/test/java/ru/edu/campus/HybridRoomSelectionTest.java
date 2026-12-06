package ru.edu.campus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;
import ru.edu.campus.policy.RoomSelectionPolicies;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.timetable.LegacyTimetableAdapter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Этап 2: политика HYBRID и расширяемость набора политик (Strategy). */
class HybridRoomSelectionTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private BookingService service;

    @BeforeEach
    void prepare() {
        service = new BookingService(DemoData.rooms(), new LegacyTimetableAdapter(new LegacyTimetableApi()));
    }

    private BookingRequest request(EventType type, int attendees, String start, String end) {
        return new BookingRequest(type, attendees, day,
            LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    @Test
    void hybridSelectsSmallestFreeRoomWithProjectorAndVideo() {
        assertEquals("A101", service.book(request(EventType.HYBRID, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void hybridSkipsBusyBestRoomAndUsesNextSuitableOne() {
        
        assertEquals("E201", service.book(request(EventType.HYBRID, 25, "09:30", "10:00")).room().id());
    }

    @Test
    void hybridRequiresVideoSystem() {
        
        assertEquals("D401", service.book(request(EventType.HYBRID, 36, "12:00", "13:00")).room().id());
    }

    @Test
    void hybridNeverUsesComputerLabEvenWithProjectorAndVideo() {
        List<Room> rooms = List.of(new Room("L1", RoomType.COMPUTER_LAB, 40, true, true));
        var onlyLab = new BookingService(rooms, new LegacyTimetableAdapter(new LegacyTimetableApi()));
        assertThrows(IllegalStateException.class,
            () -> onlyLab.book(request(EventType.HYBRID, 10, "12:00", "13:00")));
    }

    @Test
    void hybridFailsWhenNoRoomIsBigEnough() {
        assertThrows(IllegalStateException.class,
            () -> service.book(request(EventType.HYBRID, 121, "11:00", "12:00")));
    }

    @Test
    void newPolicyCanBeAddedWithoutTouchingBookingService() {
        var policies = RoomSelectionPolicies.defaults().with(EventType.LAB,
            (room, req) -> room.type() == RoomType.SEMINAR_ROOM && room.capacity() >= req.attendees());
        var custom = new BookingService(DemoData.rooms(),
            new LegacyTimetableAdapter(new LegacyTimetableApi()), policies, List.of());
        assertEquals("C301", custom.book(request(EventType.LAB, 10, "12:00", "13:00")).room().id());
    }
}
