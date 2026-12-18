package pl.training.exercises.m9.ex08_shipment_events.solution.events;

import pl.training.exercises.m9.ex08_shipment_events.Database;

/** Skrzynka odbiorcza: przetworzone zdarzenia per odbiorca, zapisywane w transakcji odbiorcy. */
public class Inbox {
    private final Database db;

    public Inbox(Database db) {
        this.db = db;
    }

    public boolean firstDelivery(String receiver, DomainEvent event) {
        return db.table("inbox").putIfAbsent(receiver + ":" + event.eventId(), Boolean.TRUE) == null;
    }
}
