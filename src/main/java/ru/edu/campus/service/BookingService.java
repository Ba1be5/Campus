package ru.edu.campus.service;

import ru.edu.campus.events.BookingEvent;
import ru.edu.campus.events.BookingListener;
import ru.edu.campus.events.ConsoleNotificationListener;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.policy.RoomSelectionPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.TimeInterval;
import ru.edu.campus.timetable.TimetableSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;


public final class BookingService {
    private final List<Room> rooms;
    private final TimetableSource timetable;
    private final RoomSelectionPolicies policies;
    private final List<BookingListener> listeners;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService(List<Room> rooms, TimetableSource timetable) {
        this(rooms, timetable, RoomSelectionPolicies.defaults(), List.of());
    }

    public BookingService(List<Room> rooms, TimetableSource timetable,
                          RoomSelectionPolicies policies, List<BookingListener> listeners) {
        this.rooms = List.copyOf(rooms);
        this.timetable = Objects.requireNonNull(timetable, "timetable");
        this.policies = Objects.requireNonNull(policies, "policies");
        this.listeners = List.copyOf(listeners);
    }


    @Deprecated
    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, new LegacyTimetableAdapter(legacyApi), RoomSelectionPolicies.defaults(),
            List.of(new ConsoleNotificationListener()));
    }

    public Booking book(BookingRequest request) {
        RoomSelectionPolicy policy = policies.forType(request.type());

        Room room = rooms.stream()
            .filter(candidate -> policy.suits(candidate, request))
            .filter(candidate -> isFree(candidate, request))
            .min(Comparator.comparingInt(Room::capacity))
            .orElseThrow(() -> new IllegalStateException("No suitable room available"));

        Booking booking = new Booking(nextId++, room, request);
        bookings.add(booking);
        publish(new BookingEvent.Created(booking));
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                publish(new BookingEvent.Cancelled(removed));
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        for (TimeInterval busy : timetable.busyIntervals(room.id(), request.date())) {
            if (busy.overlaps(request.start(), request.end())) return false;
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && new TimeInterval(current.request().start(), current.request().end())
                        .overlaps(request.start(), request.end())) {
                return false;
            }
        }
        return true;
    }

    private void publish(BookingEvent event) {
        for (BookingListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
