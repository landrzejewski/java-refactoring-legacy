package pl.training.workshop.m6.s02_polymorphism.step2;

import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: ten sam ruch dla REGULAR i PREMIERE, potem baza abstrakcyjna i usunięcie kodu typu.
 *
 * <p>Co się zmieniło: {@code label}, {@code durationMinutes} i {@code price} są abstrakcyjne, a pola
 * {@code kind}, {@code value} i enum {@code Kind} zniknęły (nikt ich już nie czytał). Konstruktor bazy
 * przyjmuje tylko tytuł.
 *
 * <p>Jedyny {@code switch} po rodzaju został w {@code fromRow}. To właściwe miejsce: tutaj napis z bazy
 * zamienia się na obiekt, więc ktoś musi znać wszystkie rodzaje. Reszta systemu pyta obiekt i nie sprawdza,
 * czym on jest. Na krok 3 zostaje zamiana klas na rekordy (forma, nie nowe zachowanie).
 */
public abstract sealed class Screening permits RegularScreening, PremiereScreening, MarathonScreening {
    private final String title;

    Screening(String title) {
        this.title = title;
    }

    // jedyne miejsce, które zna wszystkie rodzaje - wiedza o konstrukcji, nie o zachowaniu
    public static Screening fromRow(ScreeningRow row) {
        return switch (row.kind()) {
            case "REGULAR" -> new RegularScreening(row.title(), row.value());
            case "PREMIERE" -> new PremiereScreening(row.title(), row.value());
            case "MARATHON" -> new MarathonScreening(row.title(), row.value());
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
    }

    protected final String title() {
        return title;
    }

    public abstract String label();

    public abstract int durationMinutes();

    public abstract Money price();
}
