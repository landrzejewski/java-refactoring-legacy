package pl.training.workshop.m5.s13_sealed.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s13: wyczerpujący {@code switch} po typie (pattern matching, Java 21).
 *
 * Co się zmieniło: łańcuch {@code instanceof} zastąpiło wyrażenie {@code switch} bez {@code default}.
 * Każdy wariant jest wymieniony jawnie, także {@code StandardTicket} z zerową zniżką. Kompilator
 * sprawdza, czy obsłużono wszystkie typy z {@code permits}. Ceny bez zmian.
 *
 * Uwaga: dopisanie {@code default} wyłączyłoby to sprawdzanie i przywróciło cichy błąd.
 */
public final class PriceCalculator {
    public int discountPercent(Ticket ticket) {
        return switch (ticket) {
            // zmienione w kroku 2: wariant wymieniony jawnie, bez default
            case StandardTicket _ -> 0;
            case StudentTicket _ -> 25;
            case SeniorTicket _ -> 30;
        };
    }

    public Money price(Ticket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(discountPercent(ticket)));
    }
}
