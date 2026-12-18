package pl.training.exercises.m6.ex09_category_composite.solution;

/** Komponent: węzeł drzewa katalogu - kategoria (kompozyt) albo produkt (liść). */
sealed interface CatalogNode permits Category, ProductRef {
    int productCount();
}
