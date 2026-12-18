package pl.training.workshop.m6.s01_strategy.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: strategia konkretna programu PREMIERE - bez zmian od kroku 2.
 * Brak zniżek i celowo brak sprawdzania typu biletu, tak jak w {@code start}.
 */
public final class PremiereDiscount implements DiscountPolicy {
    @Override
    public Money discount(Money base, String ticketType) {
        return Money.ZERO;
    }
}
