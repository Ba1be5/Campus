package ru.edu.campus.policy;

import ru.edu.campus.model.EventType;

import java.util.EnumMap;
import java.util.Map;


public final class RoomSelectionPolicies {
    private final Map<EventType, RoomSelectionPolicy> byType;

    private RoomSelectionPolicies(Map<EventType, RoomSelectionPolicy> byType) {
        this.byType = new EnumMap<>(byType);
    }

    /** Стандартный набор: LECTURE, EXAM, LAB, HYBRID. */
    public static RoomSelectionPolicies defaults() {
        Map<EventType, RoomSelectionPolicy> map = new EnumMap<>(EventType.class);
        map.put(EventType.LECTURE, new LectureRoomPolicy());
        map.put(EventType.EXAM, new ExamRoomPolicy());
        map.put(EventType.LAB, new LabRoomPolicy());
        map.put(EventType.HYBRID, new HybridRoomPolicy());
        return new RoomSelectionPolicies(map);
    }

    /** Новый реестр с добавленной/заменённой политикой; BookingService менять не нужно. */
    public RoomSelectionPolicies with(EventType type, RoomSelectionPolicy policy) {
        Map<EventType, RoomSelectionPolicy> copy = new EnumMap<>(byType);
        copy.put(type, java.util.Objects.requireNonNull(policy, "policy"));
        return new RoomSelectionPolicies(copy);
    }

    public RoomSelectionPolicy forType(EventType type) {
        RoomSelectionPolicy policy = byType.get(type);
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + type);
        }
        return policy;
    }
}
