package pl.training.workshop.m9.s03_packages_to_modules.start.service;

import pl.training.workshop.m9.s03_packages_to_modules.start.model.StockItem;
import pl.training.workshop.m9.s03_packages_to_modules.start.repository.StockRepository;

/** Obsługa magazynu: przyjęcie towaru i odczyt stanu. */
public class StockService {
    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public void receive(String productId, int quantity) {
        StockItem item = stockRepository.find(productId);
        if (item == null) {
            stockRepository.save(new StockItem(productId, quantity));
        } else {
            item.setQuantity(item.getQuantity() + quantity);
            stockRepository.save(item);
        }
    }

    public int available(String productId) {
        StockItem item = stockRepository.find(productId);
        return item == null ? 0 : item.getQuantity();
    }
}
