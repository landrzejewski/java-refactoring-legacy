package pl.training.workshop.m9.s07_aggregate.step4;

import java.util.HashMap;
import java.util.Map;

/**
 * Stan magazynowy - osobny agregat. Nie musi być spójny z zamówieniem w tej samej chwili (slajd 9.7, „Agregat
 * i granica transakcji”), więc zmienia się w osobnym wywołaniu, po zapisaniu zamówienia.
 */
class Inventory {
    private final Map<ProductId, Integer> available = new HashMap<>();

    Inventory(Map<String, Integer> stock) {
        stock.forEach((sku, quantity) -> available.put(new ProductId(sku), quantity));
    }

    void reserve(ProductId product, int quantity) {
        available.merge(product, -quantity, Integer::sum);
    }

    int available(ProductId product) {
        return available.getOrDefault(product, 0);
    }
}
