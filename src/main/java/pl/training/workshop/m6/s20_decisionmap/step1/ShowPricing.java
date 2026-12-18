package pl.training.workshop.m6.s20_decisionmap.step1;

import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 (wspólny dla obu ścieżek): rozplecenie osi - Substitute Algorithm i Extract Function.
 *
 * <p>Co się zmieniło: zamiast dziewięciu liczb są dwie reguły w dwóch metodach.
 * {@link #basePrice(String)} zna tylko formaty, {@link #adjustForDay(DayOfWeek, Money)} tylko
 * dni. {@code price} je składa. Zastąpienie tabeli regułą to Substitute Algorithm: zakładamy, że
 * każda komórka to "cena bazowa po korekcie dnia". To hipoteza, a potwierdza ją test, który
 * sprawdza całą tabelę.
 *
 * <p>Co zostało bez zmian: wszystkie ceny i wyjątek dla nieznanego formatu. Jedna różnica poza
 * kontraktem: dla {@code day == null} start liczył cenę jak dla zwykłego dnia, a {@code switch}
 * rzuca {@code NullPointerException}. Dzień jest wymagany, więc to akceptujemy.
 *
 * <p>To moment decyzji. Gdy nie wiemy, która oś będzie się zmieniać, zostajemy tutaj: dwie
 * czytelne metody, zero nowych typów. Krok 2 i krok 3 to dwie alternatywy budowane od tego stanu.
 */
public final class ShowPricing {
    public Money price(DayOfWeek day, String format) {
        return adjustForDay(day, basePrice(format));
    }

    private static Money basePrice(String format) {
        return switch (format) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            case "IMAX" -> Money.of("40.00");
            default -> throw new IllegalArgumentException("unknown format: " + format);
        };
    }

    private static Money adjustForDay(DayOfWeek day, Money base) {
        return switch (day) {
            case TUESDAY -> base.minus(base.percent(30));
            case SATURDAY, SUNDAY -> base.plus(Money.of("2.00"));
            default -> base;
        };
    }
}
