package pl.training.exercises.m8.ex01_rates.supplier;

/**
 * Stary dostawca kursów (biblioteka zewnętrzna, której nie zmieniamy). Zwraca tabelę jako tekst:
 * nagłówek z datą, wiersz z nazwami kolumn, a potem {@code WALUTA;JEDNOSTKA;KURS} z przecinkiem dziesiętnym.
 * Kurs dotyczy podanej liczby jednostek (np. 100 JPY).
 */
public final class LegacyRateFeed {

    private LegacyRateFeed() {
    }

    public static String download() {
        return """
                TABELA A;2026-03-02
                WALUTA;JEDNOSTKA;KURS
                USD;1;3,9870
                EUR;1;4,2950
                CHF;1;4,5612
                GBP;1;5,0123
                JPY;100;2,6750
                HUF;100;1,0915
                """;
    }
}
