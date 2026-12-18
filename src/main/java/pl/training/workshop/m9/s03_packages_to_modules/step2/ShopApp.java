package pl.training.workshop.m9.s03_packages_to_modules.step2;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;
import pl.training.workshop.m9.s03_packages_to_modules.Shop;
import pl.training.workshop.m9.s03_packages_to_modules.step2.inventory.Inventory;
import pl.training.workshop.m9.s03_packages_to_modules.step2.loyalty.LoyaltyPointsRepository;
import pl.training.workshop.m9.s03_packages_to_modules.step2.loyalty.LoyaltyService;
import pl.training.workshop.m9.s03_packages_to_modules.step2.orders.OrderController;
import pl.training.workshop.m9.s03_packages_to_modules.step2.orders.OrderRepository;
import pl.training.workshop.m9.s03_packages_to_modules.step2.orders.OrderService;

/**
 * Składanie aplikacji (composition root). Leży w pakiecie głównym wariantu, więc nie należy do żadnego modułu.
 * Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link Shop}.
 */
public final class ShopApp implements Shop {
    private final OrderController orderController;
    private final Inventory inventory;
    private final LoyaltyService loyaltyService;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopApp() {
        this.inventory = new Inventory();
        LoyaltyPointsRepository loyaltyPointsRepository = new LoyaltyPointsRepository();
        OrderRepository orderRepository = new OrderRepository();
        this.orderController = new OrderController(
                new OrderService(orderRepository, inventory, loyaltyPointsRepository));
        this.loyaltyService = new LoyaltyService(loyaltyPointsRepository);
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
        return loyaltyService.balanceOf(customerId);
    }
}
