package pl.training.workshop.m6.s01_strategy.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: strategia konkretna programu STUDENT_WEEK - student płaci połowę, pozostałe typy biletów
 * liczy strategia {@code fallback} (w praktyce {@link StandardDiscount}).
 *
 * <p>W {@code start} ten sam efekt dawał warunek {@code program.equals("STANDARD") || program.equals("STUDENT_WEEK")}.
 * Tu zależność jest jawna: program tygodnia studenta składa się z własnej reguły i innej strategii.
 * Dzięki temu nieznany typ biletu nadal daje "unknown ticket type", bo zgłasza go strategia standardowa.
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
