package pl.training.exercises.m9.ex08_shipment_events.solution.events;

import java.util.List;

import pl.training.exercises.m9.ex08_shipment_events.Database;

/** Skrzynka nadawcza: zdarzenie zapisuje się w tej samej transakcji co zmiana stanu. */
public class Outbox {
    private final Database db;

    public Outbox(Database db) {
        this.db = db;
    }

    /** Wołaj wewnątrz transakcji, która zmienia stan opisany zdarzeniem. */
    public void add(DomainEvent event) {
        db.table("outbox").put(event.eventId(), new OutboxEntry(event, false));
    }

    List<DomainEvent> pending() {
        return db.table("outbox").values().stream()
                .map(OutboxEntry.class::cast)
                .filter(entry -> !entry.delivered())
                .map(OutboxEntry::event)
                .toList();
    }

    void markDelivered(DomainEvent event) {
        db.table("outbox").put(event.eventId(), new OutboxEntry(event, true));
    }
}
