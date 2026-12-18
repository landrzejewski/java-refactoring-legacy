package pl.training.workshop.m9.s03_packages_to_modules.step4.inventory;

import java.util.HashMap;
import java.util.Map;


/** Tabela stanów magazynowych w pamięci - dostępna tylko dla klas modułu magazynu. */
class StockRepository {
    private final Map<String, StockItem> items = new HashMap<>();

    /** Zwraca wiersz albo {@code null}, gdy produktu nie ma na magazynie. */
    StockItem find(String productId) {
        return items.get(productId);
    }

    void save(StockItem item) {
        items.put(item.getProductId(), item);
    }
}
