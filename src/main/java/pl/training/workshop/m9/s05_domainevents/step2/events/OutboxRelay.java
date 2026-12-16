package pl.training.workshop.m9.s05_domainevents.step2.events;

import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step2.sales.Outbox;
import pl.training.workshop.m9.s05_domainevents.step2.sales.TicketsPaid;

/**
 * Osobny proces, który przenosi zdarzenia ze skrzynki do odbiorców. Najpierw dostarcza, potem zapisuje,
 * że dostarczył, więc po awarii wyśle zdarzenie ponownie (dostarczenie co najmniej raz).
 */
public final class OutboxRelay {
    private final Outbox outbox;
    private final EventBus<TicketsPaid> events;
    private final Faults faults;

    public OutboxRelay(Outbox outbox, EventBus<TicketsPaid> events, Faults faults) {
        this.outbox = outbox;
        this.events = events;
        this.faults = faults;
    }

    /** Dostarcza zaległe zdarzenia po kolei. Pierwszy błąd przerywa pracę do następnego uruchomienia. */
    public void run() {
        for (TicketsPaid event = outbox.next(); event != null; event = outbox.next()) {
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
