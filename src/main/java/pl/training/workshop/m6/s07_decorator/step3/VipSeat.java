package pl.training.workshop.m6.s07_decorator.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: dopłata za miejsce VIP jako Dekorator (+10.00, " +VIP").
 *
 * <p>W łańcuchu jest najbliżej rdzenia, bo w opisie VIP występuje jako pierwszy dodatek.
 */
public record VipSeat(PricedTicket inner) implements PricedTicket {
    @Override
    public Money price() {
        return inner.price().plus(Money.of("10.00"));
    }

    @Override
    public String description() {
        return inner.description() + " +VIP";
    }
}
