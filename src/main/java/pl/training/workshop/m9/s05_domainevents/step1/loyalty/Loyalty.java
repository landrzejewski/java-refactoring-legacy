package pl.training.workshop.m9.s05_domainevents.step1.loyalty;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step1.sales.TicketsPaid;

/**
 * Krok 1: odbiorca zdarzenia. Wszystko, czego potrzebuje, ma w {@code TicketsPaid}, więc nie zna już sprzedaży
 * jako obiektu (zależy tylko od typu zdarzenia).
 */
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();
    private final Faults faults;

    public Loyalty(Faults faults) {
        this.faults = faults;
    }

    public void on(TicketsPaid event) {
        faults.checkLoyalty();
        points.merge(event.email(), event.amount() / 10, Integer::sum);
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }
}
