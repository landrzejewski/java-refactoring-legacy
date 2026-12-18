package pl.training.workshop.m9.s05_bounded_context.step4.catalog;

import pl.training.workshop.m9.s05_bounded_context.step4.shared.Money;

/**
 * Model opublikowany kontekstu katalogu: produkt w znaczeniu katalogu (opis, kategoria, cena katalogowa).
 * Nie ma tu pól magazynu ani księgowości - te konteksty mają własne modele.
 */
public record CatalogProduct(String sku, String displayName, String category, Money listPrice) {
}
