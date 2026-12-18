package pl.training.workshop.m6.s01_strategy.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: strategia konkretna programu STUDENT_WEEK - bez zmian od kroku 2. Student 50%,
 * pozostałe typy biletów liczy strategia {@code fallback}, którą {@link DiscountPrograms} ustawia
 * na współdzieloną {@link StandardDiscount}.
 */
public final class StudentWeekDiscount implements DiscountPolicy {
    private final DiscountPolicy fallback;

    public StudentWeekDiscount(DiscountPolicy fallback) {
        this.fallback = fallback;
    }

    @Override
    public Money discount(Money base, String ticketType) {
        return ticketType.equals("S") ? base.percent(50) : fallback.discount(base, ticketType);
    }
}
