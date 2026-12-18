package pl.training.workshop.m6.s01_strategy.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: strategia konkretna programu PREMIERE - brak zniżek.
 *
 * <p>Celowo nie sprawdza typu biletu, tak jak gałąź w {@code start}: typ {@code X} przechodzi bez błędu.
 * "Poprawienie" tego przy okazji byłoby zmianą zachowania, której pilnuje przypadek
 * "PREMIERE nie sprawdza typu" w teście równoważności.
 */
public final class PremiereDiscount implements DiscountPolicy {
    @Override
    public Money discount(Money base, String ticketType) {
        return Money.ZERO;
    }
}
