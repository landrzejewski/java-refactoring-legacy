package pl.training.exercises.m9.ex03_billing_events.solution.billing;

import pl.training.exercises.m9.ex03_billing_events.Faults;
import pl.training.exercises.m9.ex03_billing_events.solution.events.EventBus;

/**
 * Proces, który przenosi zdarzenia ze skrzynki do odbiorców. Najpierw dostarcza, potem zapisuje, że dostarczył,
 * więc po awarii wyśle zdarzenie ponownie (dostarczenie co najmniej raz). Pierwszy błąd przerywa pracę
 * do następnego uruchomienia, dzięki czemu kolejność zdarzeń się nie zmienia.
 */
final class OutboxRelay {

    private final Outbox outbox;
    private final EventBus<InvoicePaid> events;
    private final Faults faults;

    OutboxRelay(Outbox outbox, EventBus<InvoicePaid> events, Faults faults) {
        this.outbox = outbox;
        this.events = events;
        this.faults = faults;
    }

    void run() {
        for (InvoicePaid event = outbox.next(); event != null; event = outbox.next()) {
            try {
                events.publish(event);
            } catch (RuntimeException failure) {
                return;
            }
            if (faults.crashesNow()) {
                return;
            }
            outbox.markDelivered(event);
        }
    }
}
