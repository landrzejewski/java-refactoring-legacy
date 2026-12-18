package pl.training.workshop.m9.s05_domainevents.step2.events;

import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step2.sales.Outbox;
import pl.training.workshop.m9.s05_domainevents.step2.sales.TicketsPaid;

/**
 * Krok 2: osobny proces, który przenosi zdarzenia ze skrzynki do odbiorców. Najpierw dostarcza, potem zapisuje,
 * że dostarczył, więc po awarii wyśle zdarzenie ponownie (dostarczenie co najmniej raz).
 *
 * <p>Obsługa błędów: pierwszy błąd przerywa pracę, a zdarzenie zostaje w skrzynce. Kolejność zdarzeń jest więc
 * zachowana, ale jedno zdarzenie, którego nie da się dostarczyć, wstrzymuje wszystkie następne. Jedna skrzynka
 * dla wszystkich odbiorców oznacza też, że gdy program lojalnościowy nie działa, klient nie dostaje maila.
 * W prawdziwym systemie każdy odbiorca ma zwykle własną kolejkę albo własny znacznik postępu.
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
            // okno awarii: zdarzenie dostarczone, ale nie oznaczone; następne uruchomienie wyśle je drugi raz
            if (faults.crashesNow()) {
                return;
            }
            outbox.markDelivered(event);
        }
    }
}
