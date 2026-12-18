package pl.training.workshop.m9.s03_packages_to_modules.step2.orders;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;
import pl.training.workshop.m9.s03_packages_to_modules.step2.inventory.Inventory;
import pl.training.workshop.m9.s03_packages_to_modules.step2.loyalty.LoyaltyPointsRepository;

/**
 * Składanie zamówienia. Stan magazynu zmienia już moduł magazynu przez swoje wejście {@link Inventory}.
 * Reguła punktów i tabela punktów są jeszcze tutaj - to następny krok.
 */
public class OrderService {
    private final OrderRepository orderRepository;
    private final Inventory inventory;
    private final LoyaltyPointsRepository loyaltyPointsRepository;

    public OrderService(OrderRepository orderRepository, Inventory inventory,
                        LoyaltyPointsRepository loyaltyPointsRepository) {
        this.orderRepository = orderRepository;
        this.inventory = inventory;
        this.loyaltyPointsRepository = loyaltyPointsRepository;
    }

    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        inventory.reserve(new ProductId(productId), quantity);

        BigDecimal orderTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        String id = orderRepository.nextId();
        orderRepository.save(new Order(id, customerId, productId, quantity, orderTotal));

        // moduł zamówień zna regułę naliczania i tabelę punktów
        int points = orderTotal.intValue() / 10;
        loyaltyPointsRepository.save(customerId, loyaltyPointsRepository.find(customerId) + points);
        return id;
    }
}
