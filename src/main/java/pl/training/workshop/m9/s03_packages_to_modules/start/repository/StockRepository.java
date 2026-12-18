package pl.training.workshop.m9.s03_packages_to_modules.start.repository;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m9.s03_packages_to_modules.start.model.StockItem;

/** Tabela stanów magazynowych w pamięci. Publiczna, więc każda usługa może ją czytać i zmieniać. */
public class StockRepository {
    private final Map<String, StockItem> items = new HashMap<>();

    /** Zwraca wiersz albo {@code null}, gdy produktu nie ma na magazynie. */
    public StockItem find(String productId) {
        return items.get(productId);
    }

    public void save(StockItem item) {
        items.put(item.getProductId(), item);
    }
}
