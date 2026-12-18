package pl.training.exercises.m6.ex12_product_import.start;

import pl.training.exercises.m6.ex12_product_import.ProductImport;
import pl.training.exercises.m6.ex12_product_import.ProductStore;

/** Start: wspólna nadklasa importerów trzyma tylko katalog. Każda podklasa ma własną kopię całego importu. */
public abstract class ProductImporter implements ProductImport {
    protected final ProductStore store;

    protected ProductImporter(ProductStore store) {
        this.store = store;
    }
}
