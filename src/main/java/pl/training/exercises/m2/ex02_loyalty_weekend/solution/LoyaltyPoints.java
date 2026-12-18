package pl.training.exercises.m2.ex02_loyalty_weekend.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;

import pl.training.exercises.m2.ex02_loyalty_weekend.Loyalty;

/**
 * Rozwiązanie po trzech commitach:
 * <ol>
 *   <li>refactor: Extract Method {@code basePoints} i {@code campaignMultiplier} (testy bez zmian);</li>
 *   <li>feat: weekend podwójnie - nowy test, najpierw czerwony, potem gałąź w {@code campaignMultiplier};</li>
 *   <li>refactor: stałe i metody {@code isSinglesDay}/{@code isWeekend}.</li>
 * </ol>
 * Znany błąd (zamówienie poniżej 10 zł daje 0 pkt, regulamin obiecuje co najmniej 1) NIE jest naprawiony.
 */
public class LoyaltyPoints implements Loyalty {
    private static final BigDecimal ZLOTYS_PER_POINT = BigDecimal.TEN;
    private static final int SINGLES_DAY_MULTIPLIER = 3;
    private static final int WEEKEND_MULTIPLIER = 2;
    private static final int REGULAR_CUSTOMER_MULTIPLIER = 2;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyPoints() {
    }

    @Override
    public int pointsFor(BigDecimal amount, LocalDate orderDate, boolean regularCustomer) {
        int points = basePoints(amount) * campaignMultiplier(orderDate);
        return regularCustomer ? points * REGULAR_CUSTOMER_MULTIPLIER : points;
    }

    private int basePoints(BigDecimal amount) {
        return amount.divide(ZLOTYS_PER_POINT, 0, RoundingMode.DOWN).intValue();
    }

    /** Kampanie się nie sumują: 11 listopada w sobotę to nadal x3, nie x6. */
    private int campaignMultiplier(LocalDate day) {
        if (isSinglesDay(day)) {
            return SINGLES_DAY_MULTIPLIER;
        }
        if (isWeekend(day)) {
            return WEEKEND_MULTIPLIER;
        }
        return 1;
    }

    private static boolean isSinglesDay(LocalDate day) {
        return day.getMonth() == Month.NOVEMBER && day.getDayOfMonth() == 11;
    }

    private static boolean isWeekend(LocalDate day) {
        return day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY;
    }
}
