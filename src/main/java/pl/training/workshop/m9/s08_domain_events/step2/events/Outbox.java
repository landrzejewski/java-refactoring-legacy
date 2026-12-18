package pl.training.workshop.m9.s08_domain_events.step2.events;

import java.util.List;

import pl.training.workshop.m9.s08_domain_events.Database;

/**
 * Skrzynka nadawcza (transactional outbox): zdarzenie trafia do tabeli {@code outbox} w tej samej bazie
 * i w tej samej transakcji co zmiana stanu. Oba zapisy udają się albo żaden - nie ma problemu podwójnego zapisu.
 */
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
