package pl.training.workshop.m9.s03_boundedcontexts;

import java.util.Map;

/**
 * Wspólna tabela seansów, wspólna dla wszystkich wariantów. Kto woła {@code ScreeningTable.find}, ten zna
 * kształt tabeli. S03ContextMapTest liczy takie pliki: w kroku 2 są trzy, w kroku 3 został jeden.
 */
public final class ScreeningTable {
    private static final Map<String, ScreeningRow> ROWS = Map.of(
            "S1", new ScreeningRow("S1", "Diuna", "Dune", "Sala 1", "IMAX", 10, "Warner", 1, false),
            "S2", new ScreeningRow("S2", "Kraina Lodu", "Frozen", "Sala 2", "3D", 7, "Disney", 2, true),
            "S3", new ScreeningRow("S3", "Amator", null, "Sala 3", "2D", 9, "Filmoteka", 6, false));

    private ScreeningTable() {
    }

    public static ScreeningRow find(String id) {
        ScreeningRow row = ROWS.get(id);
        if (row == null) {
            throw new IllegalArgumentException("no screening " + id);
        }
        return row;
    }
}
