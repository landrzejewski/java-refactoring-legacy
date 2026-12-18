package pl.training.workshop.m6.s20_decisionmap.step2;

import java.time.DayOfWeek;
import java.util.Objects;
import java.util.function.Function;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 (ścieżka A - często zmienia się reguła dnia): Replace Conditional Logic with Strategy.
 *
 * <p>Role: {@code ShowPricing} to <b>kontekst</b>, {@link DayPolicy} to <b>strategia</b>, a
 * kalendarz ({@code Function<DayOfWeek, DayPolicy>}) wybiera strategię dla dnia. Kalendarz jest
 * wstrzykiwany przez konstruktor, a konstruktor bezargumentowy daje kalendarz standardowy, więc
 * dotychczasowi klienci działają bez zmian.
 *
 * <p>Format zostaje prostym {@code switch} w {@code basePrice}, bo na tej ścieżce zakładamy, że
 * jest stabilny. Wzór nie powstaje "na zapas" dla obu osi.
 *
 * <p>Koszt: dwa nowe typy i pośredniość. Kiedy to przesada: gdy reguły dnia od lat się nie
 * zmieniają - wtedy wystarczy krok 1.
 */
public final class ShowPricing {
    private final Function<DayOfWeek, DayPolicy> calendar;

    public ShowPricing() {
        this(DayPolicies::standard);
    }

    public ShowPricing(Function<DayOfWeek, DayPolicy> calendar) {
        this.calendar = Objects.requireNonNull(calendar, "calendar");
    }

    public Money price(DayOfWeek day, String format) {
        // Java liczy najpierw calendar.apply(day), dopiero potem basePrice(format). Kalendarz
        // nie ma skutków ubocznych, więc nieznany format daje ten sam wyjątek co w kroku 1.
        return calendar.apply(day).apply(basePrice(format));
    }

    private static Money basePrice(String format) {
        return switch (format) {
            case "2D" -> Money.of("25.00");
            case "3D" -> Money.of("32.00");
            case "IMAX" -> Money.of("40.00");
            default -> throw new IllegalArgumentException("unknown format: " + format);
        };
    }
}
