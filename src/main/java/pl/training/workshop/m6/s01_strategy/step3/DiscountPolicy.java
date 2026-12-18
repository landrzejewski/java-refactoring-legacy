package pl.training.workshop.m6.s01_strategy.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: kontrakt strategii (rola <b>Strategy</b>) - bez zmian od kroku 1.
 *
 * <p>Interfejs jest otwarty: nowy program zniżek może dodać każdy, nawet lambdą
 * ({@code (base, type) -> base.percent(50)}). Dlatego nie jest {@code sealed} - interfejs zapieczętowany
 * nie byłby interfejsem funkcyjnym, a punkt rozszerzeń ma być otwarty.
 */
@FunctionalInterface
public interface DiscountPolicy {
    Money discount(Money base, String ticketType);
}
