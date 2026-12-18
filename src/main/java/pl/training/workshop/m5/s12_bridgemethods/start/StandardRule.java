package pl.training.workshop.m5.s12_bridgemethods.start;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.StandardTicket;

/**
 * Stan wyjściowy sceny s12: reguła ceny biletu normalnego (cena bazowa).
 *
 * Nie ma wspólnego typu z {@link StudentRule}; rejestr znajduje ją refleksją po nazwie {@code apply}.
 */
public final class StandardRule {
    public Money apply(StandardTicket ticket) {
        return ticket.basePrice();
    }
}
