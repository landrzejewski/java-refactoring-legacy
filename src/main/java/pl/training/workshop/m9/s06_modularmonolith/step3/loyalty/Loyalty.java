package pl.training.workshop.m9.s06_modularmonolith.step3.loyalty;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingCancelled;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.TicketsPaid;

/**
 * Krok 3: właściciel punktów reaguje na zdarzenia sprzedaży ({@code TicketsPaid}, {@code BookingCancelled}),
 * zamiast czekać na jej polecenia {@code award} i {@code takeBack}. Dzięki temu sprzedaż nie zna modułu lojalności.
 */
public final class Loyalty {
    private final Map<String, Integer> points = new HashMap<>();

    public void on(SalesEvent event) {
        switch (event) {
            case TicketsPaid paid -> points.put(paid.email(), points(paid.email()) + pointsFor(paid.ticketsSum()));
            case BookingCancelled cancelled -> takeBack(cancelled.email(), pointsFor(cancelled.ticketsSum()));
            default -> {
                // pozostałe zdarzenia nie zmieniają punktów
            }
        }
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }

    public int pointsFor(double ticketsSum) {
        return (int) (ticketsSum / 10);
    }

    private void takeBack(String email, int lost) {
        if (lost > 0) {
            points.put(email, Math.max(0, points(email) - lost));
        }
    }
}
