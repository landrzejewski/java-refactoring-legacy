package pl.training.workshop.m9.s03_packages_to_modules.step4.orders;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.step4.inventory.Inventory;
import pl.training.workshop.m9.s03_packages_to_modules.step4.loyalty.Loyalty;

/**
 * Wejście modułu zamówień - jedyna klasa publiczna w pakiecie {@code orders}. Publiczny konstruktor przyjmuje
 * tylko wejścia innych modułów i sam składa wnętrze modułu, bo {@code OrderService} i {@code OrderRepository}
 * są już pakietowe i aplikacja nie może ich utworzyć.
 */
public class OrderController {
    private final OrderService orderService;

    public OrderController(Inventory inventory, Loyalty loyalty) {
        this.orderService = new OrderService(new OrderRepository(), inventory, loyalty);
    }

    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        return orderService.placeOrder(customerId, productId, quantity, unitPrice);
    }
}
