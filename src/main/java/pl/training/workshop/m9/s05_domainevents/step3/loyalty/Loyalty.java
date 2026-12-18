package pl.training.workshop.m9.s05_domainevents.step3.loyalty;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step3.events.ProcessedEvents;
import pl.training.workshop.m9.s05_domainevents.step3.sales.TicketsPaid;

/**
 * Krok 3: odbiorca idempotentny. Drugie dostarczenie tego samego zdarzenia niczego nie zmienia.
 * Identyfikator dopisuje dopiero po naliczeniu punktów, więc gdy {@code checkLoyalty} rzuci wyjątek,
 * zdarzenie zostanie obsłużone przy następnej próbie.
 */
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();
    private final ProcessedEvents processed = new ProcessedEvents();
    private final Faults faults;

    public Loyalty(Faults faults) {
        this.faults = faults;
    }

    public void on(TicketsPaid event) {
        // bookingId jest tu identyfikatorem zdarzenia: jedna rezerwacja = jedno TicketsPaid
        if (processed.contains(event.bookingId())) {
            return;
        }
        faults.checkLoyalty();
        points.merge(event.email(), event.amount() / 10, Integer::sum);
        processed.add(event.bookingId());
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }
}
