package pl.training.workshop.m5.s09_overloading.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s09: jedno {@code price(Ticket)}.
 *
 * Cena to cena bazowa minus zniżka odczytana z biletu. Przeciążenie dla {@code StudentTicket} usunięte
 * (Safe Delete), bo bilet sam wie, ile ma zniżki.
 */
public final class PriceList {
    public Money price(Ticket ticket) {
        // zmienione w kroku 1: zniżkę podaje bilet, wybór implementacji w czasie działania
        return ticket.basePrice().minus(ticket.basePrice().percent(ticket.discountPercent()));
    }
}
