package pl.training.exercises.m9.ex08_shipment_events.solution.events;

import pl.training.exercises.m9.ex08_shipment_events.Database;

/** Przekaźnik uruchamiany cyklicznie: dostarcza co najmniej raz, nieudane próby ponawia w następnym przebiegu. */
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
            try {
                events.publish(event);
            } catch (RuntimeException deliveryFailed) {
                continue; // zostaje w skrzynce
            }
            db.inTransaction("outbox.markDelivered", () -> outbox.markDelivered(event));
        }
    }
}
