package pl.training.exercises.m8.ex05_codemod_billing.solution.pricing;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Kalendarz promocji. Commit 2: bramka zabrania bezargumentowego {@code LocalDate.now} w {@code pricing}; jedyne
 * pozostałe wywołanie ({@code isEndOfMonth}) jest w stanie bazowym {@code pricing-baseline.txt}.
 */
public class PromoCalendar {
    private final Clock clock;

    public PromoCalendar(Clock clock) {
        this.clock = clock;
    }

    public boolean isPromoDay() {
        return LocalDate.now(clock).getDayOfWeek() == DayOfWeek.WEDNESDAY;
    }

    public boolean isEndOfMonth() {
        LocalDate today = LocalDate.now();
        return today.equals(today.withDayOfMonth(today.lengthOfMonth()));
    }

    public boolean isFirstDayOfMonth() {
        return LocalDate.now(clock).getDayOfMonth() == 1;
    }
}
