package pl.training.workshop.m9.s08_domain_events.step3.events;

import pl.training.workshop.m9.s08_domain_events.Database;

/**
 * Przekaźnik: czyta niedostarczone wpisy skrzynki w kolejności zapisu, przekazuje je odbiorcom przez szynę
 * i oznacza jako dostarczone. W monolicie modułowym odbiorcy są w tym samym procesie, więc obywa się bez brokera.
 *
 * <p>Krok 3: przekaźnik działa jako osobne zadanie cykliczne, a nieudane dostarczenie zostaje w skrzynce
 * i jest ponawiane w następnym przebiegu. Gwarancja: co najmniej raz. Awaria po przekazaniu zdarzenia,
 * a przed oznaczeniem go, oznacza ponowne dostarczenie - odbiorcy jeszcze tego nie rozpoznają.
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
            try {
                events.publish(event);
            } catch (RuntimeException deliveryFailed) {
                continue; // zostaje w skrzynce, ponowimy w następnym przebiegu
            }
            db.inTransaction("outbox.markDelivered", () -> outbox.markDelivered(event));
        }
    }
}
