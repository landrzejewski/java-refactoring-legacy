package pl.training.exercises.m6.ex09_category_composite.solution;

/** Liść: jeden produkt przypięty do kategorii. */
record ProductRef(String sku) implements CatalogNode {
    @Override
    public int productCount() {
        return 1;
    }
}
