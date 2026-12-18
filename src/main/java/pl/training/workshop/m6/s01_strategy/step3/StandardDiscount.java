package pl.training.workshop.m6.s01_strategy.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: strategia konkretna programu STANDARD - bez zmian od kroku 2. Bez pól, więc
 * {@link DiscountPrograms} trzyma jedną współdzieloną instancję.
 */
public final class StandardDiscount implements DiscountPolicy {
    @Override
    public Money discount(Money base, String ticketType) {
        int percent = switch (ticketType) {
            case "N" -> 0;
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
        };
        return base.percent(percent);
    }
}
