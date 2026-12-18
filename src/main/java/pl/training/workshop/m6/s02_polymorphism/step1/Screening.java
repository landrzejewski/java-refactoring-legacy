package pl.training.workshop.m6.s02_polymorphism.step1;

import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: Replace Type Code with Subclasses dla jednej wartości (w 1. wydaniu Fowlera: Extract Subclass)
 * i Replace Conditional with Polymorphism dla gałęzi MARATHON.
 *
 * <p>Co się zmieniło: klasa przestała być {@code final}, jest {@code sealed} z jedną podklasą
 * {@link MarathonScreening}. Konstruktor ma dostęp pakietowy, doszedł chroniony akcesor {@code title()}.
 * {@code fromRow} tworzy maraton jako podklasę, a gałęzie MARATHON w trzech {@code switch} są martwe
 * i rzucają {@link IllegalStateException}, żeby błąd w przekierowaniu był głośny, a nie dawał złych liczb.
 *
 * <p>Co bez zmian: wyniki dla wszystkich rodzajów i wyjątek dla nieznanego rodzaju. Zwykły seans i premiera
 * nadal idą przez {@code switch} - zostają na następny krok. Celowo przenosimy jeden rodzaj naraz.
 */
public sealed class Screening permits MarathonScreening {
    public enum Kind { REGULAR, PREMIERE, MARATHON }

    private final Kind kind;
    private final String title;
    private final int value;

    Screening(Kind kind, String title, int value) {
        this.kind = kind;
        this.title = title;
        this.value = value;
    }

    public static Screening fromRow(ScreeningRow row) {
        return switch (row.kind()) {
            case "REGULAR" -> new Screening(Kind.REGULAR, row.title(), row.value());
            case "PREMIERE" -> new Screening(Kind.PREMIERE, row.title(), row.value());
            case "MARATHON" -> new MarathonScreening(row.title(), row.value());
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
    }

    protected final String title() {
        return title;
    }

    public String label() {
        return switch (kind) {
            case REGULAR -> title;
            case PREMIERE -> "Premiera: " + title;
            case MARATHON -> throw new IllegalStateException("handled by MarathonScreening"); // martwa gałąź
        };
    }

    public int durationMinutes() {
        return switch (kind) {
            case REGULAR -> 20 + value;
            case PREMIERE -> 30 + value;
            case MARATHON -> throw new IllegalStateException("handled by MarathonScreening");
        };
    }

    public Money price() {
        return switch (kind) {
            case REGULAR -> Money.of("25.00");
            case PREMIERE -> Money.of("35.00");
            case MARATHON -> throw new IllegalStateException("handled by MarathonScreening");
        };
    }
}
