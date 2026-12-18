package pl.training.workshop.m3.s03_cohesion_coupling.step1;

import pl.training.workshop.m3.s03_cohesion_coupling.InsufficientStock;

/**
 * Krok 1: pozycja sama pilnuje niezmiennika „stan nie jest ujemny”. Klienci mówią, co zrobić
 * ({@code reserve}), zamiast pobierać stan i decydować za obiekt (Tell, Don't Ask). Settera nie ma,
 * więc reguły nie da się ominąć - także w kodzie dopisanym później.
 */
class StockItem {
    private final String sku;
    private int available;

    StockItem(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }

    String getSku() {
        return sku;
    }

    int getAvailable() {
        return available;
    }

    void reserve(int quantity) {
        if (quantity > available) {
            throw new InsufficientStock(sku, available, quantity);
        }
        available -= quantity;
    }
}
