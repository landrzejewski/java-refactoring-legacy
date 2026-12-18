package pl.training.exercises.m8.ex06_price_json;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt: stara wersja aplikacji czyta cenę z kolumny {@code price} w formacie 1 i musi widzieć aktualne
 * dane, a każda zmiana ceny to jeden zapis wiersza.
 */
abstract class PriceJsonContractTest {
    protected final ProductTable table = new ProductTable();

    /** Hook: punkt wejścia {@code ProductPrices.create(table)}. */
    protected abstract Prices prices(ProductTable table);

    /** Stara wersja aplikacji: zna tylko format 1 w kolumnie price. */
    protected BigDecimal oldVersionReads(String sku) {
        Matcher matcher = Pattern.compile("\"price\":\\s*([0-9.]+)").matcher(table.row(sku).get("price"));
        matcher.find();
        return new BigDecimal(matcher.group(1));
    }

    @Test
    @DisplayName("cena zapisana i odczytana bez zmian")
    void roundTrip() {
        Prices prices = prices(table);
        prices.setPrice("BOOK-1", new BigDecimal("89.00"));
        assertEquals(new BigDecimal("89.00"), prices.price("BOOK-1"));
    }

    @Test
    @DisplayName("stara wersja widzi aktualną cenę po każdej zmianie")
    void oldVersionSeesCurrentPrice() {
        Prices prices = prices(table);
        prices.setPrice("CABLE-1", new BigDecimal("19.99"));
        prices.setPrice("CABLE-1", new BigDecimal("17.49"));
        assertEquals(new BigDecimal("17.49"), oldVersionReads("CABLE-1"));
    }

    @Test
    @DisplayName("każda zmiana ceny to jeden zapis wiersza (zapis obu formatów atomowo)")
    void oneWritePerChange() {
        Prices prices = prices(table);
        prices.setPrice("MUG-1", new BigDecimal("24.50"));
        prices.setPrice("MUG-1", new BigDecimal("22.00"));
        assertEquals(2, table.writes());
    }
}
