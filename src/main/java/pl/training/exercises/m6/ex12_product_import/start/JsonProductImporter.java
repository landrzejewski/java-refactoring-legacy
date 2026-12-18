package pl.training.exercises.m6.ex12_product_import.start;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.training.exercises.m6.ex12_product_import.ProductStore;

/**
 * Import z API marketplace'u: JSON Lines, jeden obiekt w linii, np.
 * {@code {"sku":"BOOK-1","name":"Refaktoryzacja","price":"89.00"}}. Kopia algorytmu z {@link CsvProductImporter}.
 */
public class JsonProductImporter extends ProductImporter {
    private static final Pattern RECORD =
            Pattern.compile("\\{\"sku\":\"([^\"]*)\",\"name\":\"([^\"]*)\",\"price\":\"([^\"]*)\"}");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public JsonProductImporter(ProductStore store) {
        super(store);
    }

    @Override
    public String importFrom(String content) {
        int ok = 0;
        int bad = 0;
        for (String raw : content.split("\n")) {
            if (raw.isBlank()) {
                continue;
            }
            Matcher m = RECORD.matcher(raw.trim());
            if (!m.matches()) {
                bad++;
                continue;
            }
            BigDecimal price;
            try {
                price = new BigDecimal(m.group(3));
            } catch (NumberFormatException e) {
                bad++;
                continue;
            }
            if (m.group(1).isBlank() || price.signum() < 0) { // cena 0 przechodzi - gratisy? błąd? nikt nie wie
                bad++;
                continue;
            }
            store.upsert(m.group(1), m.group(2), price);
            ok++;
        }
        return "imported " + ok + ", rejected " + bad;
    }
}
