package pl.training.workshop.m5.s05_extractsubclass.step4;

import pl.training.workshop.shared.Money;

/**
 * Krok 4 sceny s05 (rozwiązanie): flaga {@code premiere} usunięta.
 *
 * Co się zmieniło: {@code price()} liczy tylko cenę formatu, a dopłatę premierową dodaje override
 * w {@link PremiereScreening}. Pole flagi i parametr konstruktora zniknęły (Remove Flag Argument,
 * Safe Delete). Wariant wyraża teraz klasa runtime, a nie pole.
 *
 * Zachowanie bez zmian. Klasa jest {@code sealed}, więc {@code switch} po seansach może być wyczerpujący.
 */
public sealed class Screening permits PremiereScreening {
    private final String title;
    private final String format;

    protected Screening(String title, String format) {
        this.title = title;
        this.format = format;
    }

    public static Screening regular(String title, String format) {
        return new Screening(title, format);
    }

    public static Screening premiere(String title, String format, String guest) {
        return new PremiereScreening(title, format, guest);
    }

    public Money price() {
        return switch (format) {
            case "IMAX" -> Money.of("40.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("25.00");
        };
    }

    public String describe() {
        return title + " (" + format + ")";
    }
}
