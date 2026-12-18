package pl.training.exercises.m8.ex06_price_json.solution;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m8.ex06_price_json.Backfill;
import pl.training.exercises.m8.ex06_price_json.ProductTable;

/**
 * Uzupełnianie {@code price_v2} z {@code price}. Idempotentne: wiersz z formatem 2 zgodnym z formatem 1 jest
 * pomijany. Wiersz z formatem 2 niezgodnym (zapis starej instancji) wymaga ponownego przetworzenia.
 */
public final class PriceBackfill implements Backfill {
    private final ProductTable table;

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public PriceBackfill(ProductTable table) {
        this.table = table;
    }

    @Override
    public int runBatch(int size) {
        int processed = 0;
        for (String sku : table.skus()) {
            if (processed == size) {
                break;
            }
            Map<String, String> row = table.row(sku);
            if (needsWork(row)) {
                BigDecimal price = PriceJson.read(row.get("price"));
                table.update(sku, Map.of("price_v2", PriceJson.v2(price)));
                processed++;
            }
        }
        return processed;
    }

    @Override
    public int remaining() {
        return (int) table.skus().stream().map(table::row).filter(PriceBackfill::needsWork).count();
    }

    private static boolean needsWork(Map<String, String> row) {
        String v2 = row.get("price_v2");
        return v2 == null || PriceJson.read(v2).compareTo(PriceJson.read(row.get("price"))) != 0;
    }
}
