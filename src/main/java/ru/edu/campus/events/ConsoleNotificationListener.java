package ru.edu.campus.events;


public final class ConsoleNotificationListener implements BookingListener {
    @Override
    public void onEvent(BookingEvent event) {
        if (event instanceof BookingEvent.Created created) {
            System.out.println("[notification] Confirmed " + created.booking().id()
                + " for " + created.booking().request().organizer());
        } else if (event instanceof BookingEvent.Cancelled cancelled) {
            System.out.println("[notification] Cancelled " + cancelled.booking().id());
        }
    }
}
