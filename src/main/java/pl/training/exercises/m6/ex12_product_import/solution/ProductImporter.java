package pl.training.exercises.m6.ex12_product_import.solution;

import java.util.List;
import java.util.Optional;

import pl.training.exercises.m6.ex12_product_import.ProductImport;
import pl.training.exercises.m6.ex12_product_import.ProductStore;

/**
 * Rozwiązanie: Metoda szablonowa. {@link #importFrom(String)} ustala przebieg parse → validate → upsert → podsumowanie,
 * a podklasy dostarczają tylko to, czym formaty naprawdę się różnią.
 */
public abstract class ProductImporter implements ProductImport {
    private final ProductStore store;

    protected ProductImporter(ProductStore store) {
        this.store = store;
    }

    @Override
    public final String importFrom(String content) {
        int imported = 0;
        int rejected = 0;
        for (String record : records(content)) {
            Optional<ProductRow> row = parse(record);
            if (row.isEmpty() || !isValid(row.get())) {
                rejected++;
                continue;
            }
            store.upsert(row.get().sku(), row.get().name(), row.get().price());
            imported++;
        }
        return "imported " + imported + ", rejected " + rejected;
    }

    /** Operacja pierwotna: rekordy do przetworzenia, bez nagłówków i pustych linii. */
    protected abstract List<String> records(String content);

    /** Operacja pierwotna: rekord w postaci wiersza albo pusty wynik, gdy rekordu nie da się odczytać. */
    protected abstract Optional<ProductRow> parse(String record);

    /**
     * Hak: czy cena 0 jest dopuszczalna. Domyślnie nie (CSV). JSON pozwala - różnica o niejasnym statusie,
     * zachowana do decyzji właściciela reguły.
     */
    protected boolean allowsFreeProducts() {
        return false;
    }

    private boolean isValid(ProductRow row) {
        if (row.sku().isBlank()) {
            return false;
        }
        int sign = row.price().signum();
        return sign > 0 || (sign == 0 && allowsFreeProducts());
    }
}
