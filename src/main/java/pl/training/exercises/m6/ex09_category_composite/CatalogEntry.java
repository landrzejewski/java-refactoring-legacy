package pl.training.exercises.m6.ex09_category_composite;

/**
 * Produkt z kategorią zapisaną jako ścieżka, np. {@code "Electronics/Phones/Cases"}.
 * {@code null} oznacza produkt bez kategorii. Kontrakt ćwiczenia: nie zmieniaj.
 */
public record CatalogEntry(String sku, String categoryPath) {
}
