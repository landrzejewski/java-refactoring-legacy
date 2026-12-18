package pl.training.exercises.m8.ex05_codemod_billing.start.pricing;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Kalendarz promocji. Część kodu bierze datę z zegara, część z bezargumentowego {@code LocalDate.now} - bez wstrzykniętego
 * zegara nie da się tego przetestować ani zaplanować promocji na konkretny dzień.
 */
public class PromoCalendar {
    private final Clock clock;

    public PromoCalendar(Clock clock) {
        this.clock = clock;
    }

    public boolean isPromoDay() {
        return LocalDate.now().getDayOfWeek() == DayOfWeek.WEDNESDAY;
    }

    public boolean isEndOfMonth() {
        LocalDate today = LocalDate.now();
        return today.equals(today.withDayOfMonth(today.lengthOfMonth()));
    }

    public boolean isFirstDayOfMonth() {
        return LocalDate.now(clock).getDayOfMonth() == 1;
    }
}
