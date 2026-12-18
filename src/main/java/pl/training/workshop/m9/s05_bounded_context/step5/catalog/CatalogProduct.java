package pl.training.workshop.m9.s05_bounded_context.step5.catalog;

import pl.training.workshop.m9.s05_bounded_context.step5.shared.Money;

/**
 * Model opublikowany katalogu w wersji 2. Zespół katalogu zmienił go bez pytania odbiorców:
 * {@code displayName} nazywa się teraz {@code title}, a kategorie mają nowe kody (np. {@code C-10} zamiast {@code books}).
 */
public record CatalogProduct(String sku, String title, String categoryId, Money listPrice) {
}
