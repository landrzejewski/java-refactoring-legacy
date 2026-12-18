package pl.training.workshop.m9.s03_boundedcontexts;

/**
 * Wiersz jednej, szerokiej tabeli {@code screenings}, wspólny dla wszystkich wariantów: kolumny dokładane latami
 * przez trzy działy. Kolumna {@code special} ma trzy znaczenia, zależnie od tego, kto ją czyta.
 */
public record ScreeningRow(String id, String title, String originalTitle, String hall, String format,
        int vipFromRow, String distributor, int week, boolean special) {
}
