package pl.training.workshop.m5.s05_extractsubclass.step2;

/**
 * Krok 2 sceny s05: nowa podklasa dla premier.
 *
 * Na razie pusta: tylko przekazuje do bazy flagę {@code true} i gościa. Zachowanie przeniesiemy
 * w kroku 3 (opis i gość) i w kroku 4 (cena). Konstruktor ma dostęp pakietowy, bo obiekty tworzy
 * wyłącznie fabryka {@code Screening.premiere(...)}.
 */
public final class PremiereScreening extends Screening {
    PremiereScreening(String title, String format, String guest) {
        super(title, format, true, guest);
    }
}
