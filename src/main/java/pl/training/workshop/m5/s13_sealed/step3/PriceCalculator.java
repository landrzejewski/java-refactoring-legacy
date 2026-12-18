package pl.training.workshop.m5.s13_sealed.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s13 (rozwiązanie): obsługa {@code ChildTicket}.
 *
 * Bez nowej gałęzi kompilator zgłasza "the switch expression does not cover all possible input values".
 * Ochrona działa tylko przy rekompilacji: stary, skompilowany wcześniej {@code switch} uruchomiony
 * z nowym wariantem rzuci {@code MatchException} (test {@code oldExhaustiveSwitchThrowsMatchExceptionForNewVariant}).
 */
public final class PriceCalculator {
    public int discountPercent(Ticket ticket) {
        return switch (ticket) {
            case StandardTicket _ -> 0;
            case StudentTicket _ -> 25;
            case SeniorTicket _ -> 30;
            // dodane w kroku 3: kompilator wymusił obsługę nowego wariantu
            case ChildTicket _ -> 40;
        };
    }

    public Money price(Ticket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(discountPercent(ticket)));
    }
}
