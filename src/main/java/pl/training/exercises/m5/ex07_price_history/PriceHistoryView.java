package pl.training.exercises.m5.ex07_price_history;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Kontrakt ćwiczenia: operacje historii cen, których używają klienci. Implementuje go klasa {@code PriceHistory}
 * (konstruktor {@code PriceHistory(String sku, PriceAudit audit)} - nie zmieniaj sygnatury). Kontrakt nie wymaga,
 * żeby historia była mapą. Nie zmieniaj go.
 */
public interface PriceHistoryView {
    /** Ustala cenę od podanego dnia. Zwraca poprzednią cenę z tego dnia albo null. */
    BigDecimal put(LocalDate date, BigDecimal price);

    /** Import cennika dostawcy. */
    void putAll(Map<? extends LocalDate, ? extends BigDecimal> prices);

    /** Cena obowiązująca w podanym dniu, czyli ostatnia ustalona nie później niż tego dnia. */
    BigDecimal priceOn(LocalDate date);

    int size();
}
