package pl.training.workshop.m9.s03_packages_to_modules;

/**
 * Identyfikator produktu ze slajdu 9.3 ({@code record StockLevel(ProductId productId, int available)}).
 * Leży w pakiecie sceny, bo jest wspólny dla wszystkich wariantów; warianty używają go od kroku 2,
 * w interfejsie modułu magazynu.
 */
public record ProductId(String value) {
}
