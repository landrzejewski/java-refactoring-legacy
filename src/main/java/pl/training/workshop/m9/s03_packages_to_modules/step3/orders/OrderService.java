package pl.training.workshop.m9.s03_packages_to_modules.step3.orders;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;
import pl.training.workshop.m9.s03_packages_to_modules.step3.inventory.Inventory;
import pl.training.workshop.m9.s03_packages_to_modules.step3.loyalty.Loyalty;

/**
 * Składanie zamówienia. Moduł zamówień korzysta z magazynu i lojalności wyłącznie przez ich wejścia
 * ({@link Inventory}, {@link Loyalty}) i nie zna już ich reguł ani tabel.
 */
public class OrderService {
    private final OrderRepository orderRepository;
    private final Inventory inventory;
    private final Loyalty loyalty;

    public OrderService(OrderRepository orderRepository, Inventory inventory, Loyalty loyalty) {
        this.orderRepository = orderRepository;
        this.inventory = inventory;
        this.loyalty = loyalty;
    }

    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        inventory.reserve(new ProductId(productId), quantity);

        BigDecimal orderTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        String id = orderRepository.nextId();
        orderRepository.save(new Order(id, customerId, productId, quantity, orderTotal));

        loyalty.awardFor(customerId, orderTotal);
        return id;
    }
}
