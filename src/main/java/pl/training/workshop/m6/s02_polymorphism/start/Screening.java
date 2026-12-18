package pl.training.workshop.m6.s02_polymorphism.start;

import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

/**
 * Start: seans z polem rodzaju ({@code kind}) i tym samym {@code switch} po rodzaju w trzech metodach.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>Powtarzane instrukcje {@code switch} (Repeated Switches): {@code label}, {@code durationMinutes}
 *       i {@code price} pytają o ten sam rodzaj. Nowy rodzaj seansu (np. seans w kinie samochodowym)
 *       to zmiana w każdej z nich i w {@code fromRow}.</li>
 *   <li>Pole {@code value} ma dwa znaczenia: dla zwykłego seansu i premiery to minuty filmu,
 *       dla maratonu liczba filmów. Nazwa pola nic nie mówi, a pomyłkę widać dopiero w wyniku.</li>
 *   <li>Wiedza o jednym rodzaju (maratonie) jest rozrzucona po trzech metodach.</li>
 * </ul>
 *
 * <p>Na co patrzeć: rodzaj seansu ustala się raz, przy tworzeniu obiektu, i potem się nie zmienia.
 * Jedynym miejscem tworzenia jest {@code fromRow}, a nieznany rodzaj w danych kończy się wyjątkiem
 * z konkretnym komunikatem - to też część kontraktu.
 */
public final class Screening {
    public enum Kind { REGULAR, PREMIERE, MARATHON }

    private final Kind kind;
    private final String title;
    private final int value;

    private Screening(Kind kind, String title, int value) {
        this.kind = kind;
        this.title = title;
        this.value = value;
    }

    public static Screening fromRow(ScreeningRow row) {
        Kind kind = switch (row.kind()) {
            case "REGULAR" -> Kind.REGULAR;
            case "PREMIERE" -> Kind.PREMIERE;
            case "MARATHON" -> Kind.MARATHON;
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
        return new Screening(kind, row.title(), row.value());
    }

    public String label() {
        return switch (kind) {
            case REGULAR -> title;
            case PREMIERE -> "Premiera: " + title;
            case MARATHON -> "Maraton: " + title + " (" + value + " filmy)";
        };
    }

    public int durationMinutes() {
        return switch (kind) { // ten sam switch po raz drugi - zapach Repeated Switches
            case REGULAR -> 20 + value;
            case PREMIERE -> 30 + value;
            case MARATHON -> value * 120 + (value - 1) * 15; // tu value to liczba filmów, wyżej minuty
        };
    }

    public Money price() {
        return switch (kind) {
            case REGULAR -> Money.of("25.00");
            case PREMIERE -> Money.of("35.00");
            case MARATHON -> Money.of("20.00").times(value);
        };
    }
}
