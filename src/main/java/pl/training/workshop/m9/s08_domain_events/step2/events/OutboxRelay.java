package pl.training.workshop.m9.s08_domain_events.step2.events;

import pl.training.workshop.m9.s08_domain_events.Database;

/**
 * Przekaźnik: czyta niedostarczone wpisy skrzynki w kolejności zapisu, przekazuje je odbiorcom przez szynę
 * i oznacza jako dostarczone. W monolicie modułowym odbiorcy są w tym samym procesie, więc obywa się bez brokera.
 * Krok 2: przekaźnik wołamy jeszcze od razu po zapisie, w tym samym wywołaniu.
 */
public class OutboxRelay {
    private final Database db;
    private final Outbox outbox;
    private final DomainEvents events;

    public OutboxRelay(Database db, Outbox outbox, DomainEvents events) {
        this.db = db;
        this.outbox = outbox;
        this.events = events;
    }

    public void deliverPending() {
        for (DomainEvent event : outbox.pending()) {
            events.publish(event);
            db.inTransaction("outbox.markDelivered", () -> outbox.markDelivered(event));
        }
    }
}
