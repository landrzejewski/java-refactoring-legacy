package pl.training.workshop.m9.s03_packages_to_modules.start.service;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.start.model.Order;
import pl.training.workshop.m9.s03_packages_to_modules.start.model.StockItem;
import pl.training.workshop.m9.s03_packages_to_modules.start.repository.LoyaltyPointsRepository;
import pl.training.workshop.m9.s03_packages_to_modules.start.repository.OrderRepository;
import pl.training.workshop.m9.s03_packages_to_modules.start.repository.StockRepository;

/**
 * Składanie zamówienia. Usługa sama zmienia stan magazynu i sama stosuje regułę punktów lojalnościowych,
 * bo w pakietach technicznych wszystkie repozytoria są publiczne i „pod ręką”.
 */
public class OrderService {
    private final OrderRepository orderRepository;
    private final StockRepository stockRepository;
    private final LoyaltyPointsRepository loyaltyPointsRepository;

    public OrderService(OrderRepository orderRepository, StockRepository stockRepository,
                        LoyaltyPointsRepository loyaltyPointsRepository) {
        this.orderRepository = orderRepository;
        this.stockRepository = stockRepository;
        this.loyaltyPointsRepository = loyaltyPointsRepository;
    }

    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        StockItem stock = stockRepository.find(productId);
        if (stock == null || stock.getQuantity() < quantity) {
            throw new IllegalStateException("out of stock " + productId);
        }
        stock.setQuantity(stock.getQuantity() - quantity);
        stockRepository.save(stock);

        BigDecimal orderTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        String id = orderRepository.nextId();
        orderRepository.save(new Order(id, customerId, productId, quantity, orderTotal));

        // moduł zamówień zna regułę naliczania i tabelę punktów
        int points = orderTotal.intValue() / 10;
        loyaltyPointsRepository.save(customerId, loyaltyPointsRepository.find(customerId) + points);
        return id;
    }
}
