package pl.training.exercises.m8.ex06_price_json;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m8.ex06_price_json.solution.PriceBackfill;

/** Rozwiązanie: kontrakt plus format 2, uzupełnianie i czytelnik obu wersji. */
@DisplayName("m8/ex06 solution")
final class SolutionTest extends PriceJsonContractTest {
    @Override
    protected Prices prices(ProductTable table) {
        return pl.training.exercises.m8.ex06_price_json.solution.ProductPrices.create(table);
    }

    @Test
    @DisplayName("format 2: wersja, kwota w groszach, waluta")
    void writesVersion2() {
        prices(table).setPrice("CABLE-1", new BigDecimal("19.99"));
        assertEquals("{\"v\":2,\"amountMinor\":1999,\"currency\":\"PLN\"}", table.row("CABLE-1").get("price_v2"));
    }

    @Test
    @DisplayName("grosze liczone dokładnie: 0.29 to 29, nie 28 (0.29 * 100 w double to 28.999...)")
    void minorUnitsAreExact() {
        Prices prices = prices(table);
        prices.setPrice("CANDY", new BigDecimal("0.29"));
        prices.setPrice("PEN", new BigDecimal("1.1"));
        assertEquals("{\"v\":2,\"amountMinor\":29,\"currency\":\"PLN\"}", table.row("CANDY").get("price_v2"));
        assertEquals("{\"v\":2,\"amountMinor\":110,\"currency\":\"PLN\"}", table.row("PEN").get("price_v2"));
    }

    @Test
    @DisplayName("czytelnik obsługuje wiersz jeszcze nieuzupełniony (tylko format 1)")
    void readsVersion1Rows() {
        table.insert("OLD-1", Map.of("price", "{\"price\": 49.90}"));
        assertEquals(new BigDecimal("49.90"), prices(table).price("OLD-1"));
    }

    @Test
    @DisplayName("uzupełnianie: postęp do zera, drugie uruchomienie bez zmian i bez zapisów")
    void backfillIsIdempotent() {
        table.insert("OLD-1", Map.of("price", "{\"price\": 49.90}"));
        table.insert("OLD-2", Map.of("price", "{\"price\": 0.29}"));
        prices(table);
        PriceBackfill backfill = new PriceBackfill(table);
        assertEquals(2, backfill.remaining());
        backfill.runBatch(10);
        assertEquals(0, backfill.remaining());
        Map<String, Map<String, String>> snapshot = table.snapshot();
        int writes = table.writes();
        assertEquals(0, backfill.runBatch(10));
        assertEquals(snapshot, table.snapshot());
        assertEquals(writes, table.writes());
        assertEquals("{\"v\":2,\"amountMinor\":29,\"currency\":\"PLN\"}", table.row("OLD-2").get("price_v2"));
    }

    @Test
    @DisplayName("zapis starej instancji (tylko format 1) po uzupełnieniu jest wykryty jako nieaktualny")
    void staleWriteFromOldInstanceDetected() {
        Prices prices = prices(table);
        prices.setPrice("BOOK-1", new BigDecimal("89.00"));
        table.update("BOOK-1", Map.of("price", "{\"price\": 79.00}"));
        PriceBackfill backfill = new PriceBackfill(table);
        assertEquals(1, backfill.remaining());
        backfill.runBatch(10);
        assertEquals(new BigDecimal("79.00"), prices.price("BOOK-1"));
    }
}
