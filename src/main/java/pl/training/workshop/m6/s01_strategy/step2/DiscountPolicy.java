package pl.training.workshop.m6.s01_strategy.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: kontrakt strategii (rola <b>Strategy</b>) - bez zmian względem kroku 1.
 * Implementują go teraz trzy strategie konkretne: {@link StandardDiscount}, {@link StudentWeekDiscount}
 * i {@link PremiereDiscount}.
 */
@FunctionalInterface
public interface DiscountPolicy {
    Money discount(Money base, String ticketType);
}
