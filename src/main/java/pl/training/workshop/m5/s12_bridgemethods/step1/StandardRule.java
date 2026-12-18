package pl.training.workshop.m5.s12_bridgemethods.step1;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.StandardTicket;

/**
 * Krok 1 sceny s12: reguła implementuje {@code PriceRule<StandardTicket>}.
 *
 * Treść {@code apply} bez zmian. W pliku {@code .class} są teraz dwie metody {@code apply}: ta
 * z kodu i bridge {@code apply(Ticket)}.
 */
public final class StandardRule implements PriceRule<StandardTicket> {
    @Override
    public Money apply(StandardTicket ticket) {
        return ticket.basePrice();
    }
}
