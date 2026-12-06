package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.events.AuditLogListener;
import ru.edu.campus.events.ConsoleNotificationListener;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.policy.RoomSelectionPolicies;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.ModernTimetableAdapter;
import ru.edu.campus.timetable.TimetableSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public final class App {
    public static void main(String[] args) {
        String source = args.length > 0 ? args[0].toLowerCase() : "legacy";
        TimetableSource timetable = switch (source) {
            case "legacy" -> new LegacyTimetableAdapter(new LegacyTimetableApi());
            case "modern" -> new ModernTimetableAdapter(new ModernTimetableApi());
            default -> throw new IllegalArgumentException("Unknown source '" + source + "', use legacy|modern");
        };
        System.out.println("Timetable source: " + source);

        AuditLogListener audit = new AuditLogListener();
        BookingService bookingService = new BookingService(DemoData.rooms(), timetable,
            RoomSelectionPolicies.defaults(), List.of(new ConsoleNotificationListener(), audit));
        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);

        Booking lecture = bookingService.book(new BookingRequest(
            EventType.LECTURE, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova"));
        Booking exam = bookingService.book(new BookingRequest(
            EventType.EXAM, 21, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Prof. Petrov"));
        Booking lab = bookingService.book(new BookingRequest(
            EventType.LAB, 16, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "Assistant Kim"));
        Booking hybrid = bookingService.book(new BookingRequest(
            EventType.HYBRID, 25, day, LocalTime.of(9, 30), LocalTime.of(10, 0), "Dr. Sidorova"));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));
        System.out.println(formatter.format(hybrid));
        System.out.println("Audit log: " + audit.entries());
    }
}
