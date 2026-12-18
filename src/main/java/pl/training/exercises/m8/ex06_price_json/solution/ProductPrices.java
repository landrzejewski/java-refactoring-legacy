package pl.training.exercises.m8.ex06_price_json.solution;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m8.ex06_price_json.Prices;
import pl.training.exercises.m8.ex06_price_json.ProductTable;

/**
 * Rozwiązanie (kroki 1-4 rozszerz/zwęź): kolumna {@code price_v2} dopuszczająca NULL, zapis obu formatów
 * w jednym poleceniu, odczyt z {@code price_v2}, gdy jest, inaczej z {@code price}. Kolumna {@code price}
 * zostaje do kroku 5 - czyta ją stara wersja aplikacji.
 */
public final class ProductPrices implements Prices {
    private final ProductTable table;

    private ProductPrices(ProductTable table) {
        this.table = table;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static Prices create(ProductTable table) {
        table.addNullableColumn("price_v2");
        return new ProductPrices(table);
    }

    @Override
    public void setPrice(String sku, BigDecimal price) {
        Map<String, String> values = Map.of("price", PriceJson.v1(price), "price_v2", PriceJson.v2(price));
        if (table.hasRow(sku)) {
            table.update(sku, values);
        } else {
            table.insert(sku, values);
        }
    }

    @Override
    public BigDecimal price(String sku) {
        Map<String, String> row = table.row(sku);
        String json = row.get("price_v2") != null ? row.get("price_v2") : row.get("price");
        return PriceJson.read(json);
    }
}
