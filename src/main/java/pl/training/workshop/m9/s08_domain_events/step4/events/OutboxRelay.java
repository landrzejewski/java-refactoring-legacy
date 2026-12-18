package pl.training.workshop.m9.s08_domain_events.step4.events;

import java.util.HashSet;
import java.util.Set;

import pl.training.workshop.m9.s08_domain_events.Database;

/**
 * Przekaźnik: czyta niedostarczone wpisy skrzynki w kolejności zapisu, przekazuje je odbiorcom przez szynę
 * i oznacza jako dostarczone. W monolicie modułowym odbiorcy są w tym samym procesie, więc obywa się bez brokera.
 *
 * <p>Krok 3: przekaźnik działa jako osobne zadanie cykliczne, a nieudane dostarczenie zostaje w skrzynce
 * i jest ponawiane w następnym przebiegu. Gwarancja: co najmniej raz. Awaria po przekazaniu zdarzenia,
 * a przed oznaczeniem go, oznacza ponowne dostarczenie - odbiorcy rozpoznają je w {@link Inbox}.
 *
 * <p>Krok 4: gdy zdarzenie zamówienia nie dojdzie, kolejne zdarzenia tego samego zamówienia czekają do
 * następnego przebiegu - kolejność per agregat. Zdarzenia innych zamówień idą dalej.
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
        Set<String> blocked = new HashSet<>();
        for (DomainEvent event : outbox.pending()) {
            if (blocked.contains(event.aggregateId())) {
                continue; // wcześniejsze zdarzenie tego zamówienia nie doszło - zachowujemy kolejność
            }
            try {
                events.publish(event);
            } catch (RuntimeException deliveryFailed) {
                blocked.add(event.aggregateId()); // zostaje w skrzynce, ponowimy w następnym przebiegu
                continue;
            }
            db.inTransaction("outbox.markDelivered", () -> outbox.markDelivered(event));
        }
    }
}
