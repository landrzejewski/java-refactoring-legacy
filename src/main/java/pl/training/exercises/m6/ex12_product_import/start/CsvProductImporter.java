package pl.training.exercises.m6.ex12_product_import.start;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex12_product_import.ProductStore;

/**
 * Import z CSV hurtowni: {@code sku;name;price}, pierwsza linia to nagłówek.
 * Przebieg: parsowanie, walidacja, zapis, podsumowanie - ten sam co w {@link JsonProductImporter}.
 */
public class CsvProductImporter extends ProductImporter {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CsvProductImporter(ProductStore store) {
        super(store);
    }

    @Override
    public String importFrom(String content) {
        int imported = 0;
        int rejected = 0;
        String[] lines = content.split("\n");
        for (int i = 1; i < lines.length; i++) { // linia 0 to nagłówek
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] cols = line.split(";");
            if (cols.length != 3) {
                rejected++;
                continue;
            }
            String sku = cols[0].trim();
            String name = cols[1].trim();
            BigDecimal price;
            try {
                price = new BigDecimal(cols[2].trim());
            } catch (NumberFormatException e) {
                rejected++;
                continue;
            }
            if (sku.isEmpty() || price.signum() <= 0) {
                rejected++;
                continue;
            }
            store.upsert(sku, name, price);
            imported++;
        }
        return "imported " + imported + ", rejected " + rejected;
    }
}
