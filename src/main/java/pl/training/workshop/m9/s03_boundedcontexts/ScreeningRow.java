package pl.training.workshop.m9.s03_boundedcontexts;

/** Wiersz jednej, szerokiej tabeli screenings (stabilny): kolumny dokładane latami przez trzy działy. */
public record ScreeningRow(String id, String title, String originalTitle, String hall, String format,
        int vipFromRow, String distributor, int week, boolean special) {
}
