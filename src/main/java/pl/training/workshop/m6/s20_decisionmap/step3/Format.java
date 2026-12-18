package pl.training.workshop.m6.s20_decisionmap.step3;

import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 (ścieżka B - często dochodzą formaty): format jako typ z danymi i zachowaniem.
 *
 * <p>Każda stała zna swój kod i cenę bazową, a {@link #priceOn(DayOfWeek)} liczy cenę na dany
 * dzień. {@link #of(String)} zamienia kod z zewnątrz na typ w jednym miejscu i rzuca ten sam
 * wyjątek co start. Nowy format (4DX, ScreenX) to jedna nowa stała. Format z wyjątkiem od reguły
 * dnia (np. "IMAX we wtorek bez zniżki") może nadpisać {@code priceOn} we własnym ciele stałej.
 *
 * <p>Koszt: reguła dnia jest teraz w typie formatu, więc zmiana reguły dnia dotyka tej klasy.
 * Na tej ścieżce zakładamy, że reguły dnia są stabilne.
 */
public enum Format {
    TWO_D("2D", "25.00"),
    THREE_D("3D", "32.00"),
    IMAX("IMAX", "40.00");

    private final String code;
    private final Money base;

    Format(String code, String base) {
        this.code = code;
        this.base = Money.of(base);
    }

    // tu kod (String) zamienia się w typ - dalej nikt nie porównuje napisów
    public static Format of(String code) {
        for (Format format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown format: " + code);
    }

    public Money priceOn(DayOfWeek day) {
        return switch (day) {
            case TUESDAY -> base.minus(base.percent(30));
            case SATURDAY, SUNDAY -> base.plus(Money.of("2.00"));
            default -> base;
        };
    }
}
