package pl.training.workshop.m9.s03_packages_to_modules.step2.inventory;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;

/**
 * Jedyne wejście modułu magazynu. Udostępnia operacje dziedzinowe ({@code receive}, {@code reserve},
 * {@code levelOf}), a nie {@code find/save} - reguła „czy towaru wystarczy” należy do magazynu
 * i została tu przeniesiona z {@code OrderService}.
 *
 * <p>Moduł sam tworzy swoje repozytorium: tabela stanów jest jego własnością.
 */
public class Inventory {
    private final StockRepository stockRepository = new StockRepository();

    public void receive(ProductId productId, int quantity) {
        StockItem item = stockRepository.find(productId.value());
        if (item == null) {
            stockRepository.save(new StockItem(productId.value(), quantity));
        } else {
            item.setQuantity(item.getQuantity() + quantity);
            stockRepository.save(item);
        }
    }

    /** Rezerwuje towar albo zgłasza {@code IllegalStateException("out of stock <id>")}, nic nie zmieniając. */
    public void reserve(ProductId productId, int quantity) {
        StockItem item = stockRepository.find(productId.value());
        if (item == null || item.getQuantity() < quantity) {
            throw new IllegalStateException("out of stock " + productId.value());
        }
        item.setQuantity(item.getQuantity() - quantity);
        stockRepository.save(item);
    }

    public StockLevel levelOf(ProductId productId) {
        StockItem item = stockRepository.find(productId.value());
        return new StockLevel(productId, item == null ? 0 : item.getQuantity());
    }
}
