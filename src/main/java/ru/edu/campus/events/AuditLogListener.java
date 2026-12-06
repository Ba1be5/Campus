package ru.edu.campus.events;

import java.util.ArrayList;
import java.util.List;


public final class AuditLogListener implements BookingListener {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onEvent(BookingEvent event) {
        String action = event instanceof BookingEvent.Created ? "CREATED" : "CANCELLED";
        entries.add(action + " booking#" + event.booking().id()
            + " room=" + event.booking().room().id());
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
