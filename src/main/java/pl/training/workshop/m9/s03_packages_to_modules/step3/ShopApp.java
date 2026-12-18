package pl.training.workshop.m9.s03_packages_to_modules.step3;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;
import pl.training.workshop.m9.s03_packages_to_modules.Shop;
import pl.training.workshop.m9.s03_packages_to_modules.step3.inventory.Inventory;
import pl.training.workshop.m9.s03_packages_to_modules.step3.loyalty.Loyalty;
import pl.training.workshop.m9.s03_packages_to_modules.step3.orders.OrderController;
import pl.training.workshop.m9.s03_packages_to_modules.step3.orders.OrderRepository;
import pl.training.workshop.m9.s03_packages_to_modules.step3.orders.OrderService;

/**
 * Składanie aplikacji (composition root). Leży w pakiecie głównym wariantu, więc nie należy do żadnego modułu.
 * Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link Shop}.
 */
public final class ShopApp implements Shop {
    private final OrderController orderController;
    private final Inventory inventory;
    private final Loyalty loyalty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopApp() {
        this.inventory = new Inventory();
        this.loyalty = new Loyalty();
        OrderRepository orderRepository = new OrderRepository();
        this.orderController = new OrderController(
                new OrderService(orderRepository, inventory, loyalty));
    }

    @Override
    public void receiveStock(String productId, int quantity) {
        inventory.receive(new ProductId(productId), quantity);
    }

    @Override
    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        return orderController.placeOrder(customerId, productId, quantity, unitPrice);
    }

    @Override
    public int availableStock(String productId) {
        return inventory.levelOf(new ProductId(productId)).available();
    }

    @Override
    public int pointsOf(String customerId) {
        return loyalty.balanceOf(customerId);
    }
}
