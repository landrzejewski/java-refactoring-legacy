package pl.training.exercises.m8.ex06_price_json.start;

import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.training.exercises.m8.ex06_price_json.Prices;
import pl.training.exercises.m8.ex06_price_json.ProductTable;

/**
 * Start: cena zapisana jako JSON {@code {"price": 19.99}} - liczba bez waluty i bez wersji formatu. Nowy format
 * ma być {@code {"v":2,"amountMinor":1999,"currency":"PLN"}}, a stara wersja aplikacji wciąż czyta kolumnę
 * {@code price}.
 */
public final class ProductPrices implements Prices {
    private static final Pattern PRICE = Pattern.compile("\"price\":\\s*([0-9.]+)");

    private final ProductTable table;

    private ProductPrices(ProductTable table) {
        this.table = table;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static Prices create(ProductTable table) {
        return new ProductPrices(table);
    }

    @Override
    public void setPrice(String sku, BigDecimal price) {
        Map<String, String> values = Map.of("price", "{\"price\": " + price.toPlainString() + "}");
        if (table.hasRow(sku)) {
            table.update(sku, values);
        } else {
            table.insert(sku, values);
        }
    }

    @Override
    public BigDecimal price(String sku) {
        Matcher matcher = PRICE.matcher(table.row(sku).get("price"));
        if (!matcher.find()) {
            throw new IllegalStateException("bad price json for " + sku);
        }
        return new BigDecimal(matcher.group(1));
    }
}
