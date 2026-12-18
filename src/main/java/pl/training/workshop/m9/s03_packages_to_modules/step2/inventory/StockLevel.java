package pl.training.workshop.m9.s03_packages_to_modules.step2.inventory;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;

/**
 * Model opublikowany modułu magazynu: niezmienny rekord w interfejsie modułu (slajd 9.3). Zawiera tylko to,
 * co inne moduły powinny wiedzieć. Wewnętrzny {@code StockItem} może się zmieniać bez wpływu na klientów.
 */
public record StockLevel(ProductId productId, int available) {
}
