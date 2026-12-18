package pl.training.workshop.m9.s03_packages_to_modules.step1;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.Shop;
import pl.training.workshop.m9.s03_packages_to_modules.step1.inventory.StockRepository;
import pl.training.workshop.m9.s03_packages_to_modules.step1.inventory.StockService;
import pl.training.workshop.m9.s03_packages_to_modules.step1.loyalty.LoyaltyPointsRepository;
import pl.training.workshop.m9.s03_packages_to_modules.step1.loyalty.LoyaltyService;
import pl.training.workshop.m9.s03_packages_to_modules.step1.orders.OrderController;
import pl.training.workshop.m9.s03_packages_to_modules.step1.orders.OrderRepository;
import pl.training.workshop.m9.s03_packages_to_modules.step1.orders.OrderService;

/**
 * Składanie aplikacji (composition root). Leży w pakiecie głównym wariantu, więc nie należy do żadnego modułu.
 * Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link Shop}.
 */
public final class ShopApp implements Shop {
    private final OrderController orderController;
    private final StockService stockService;
    private final LoyaltyService loyaltyService;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopApp() {
        StockRepository stockRepository = new StockRepository();
        LoyaltyPointsRepository loyaltyPointsRepository = new LoyaltyPointsRepository();
        OrderRepository orderRepository = new OrderRepository();
        this.orderController = new OrderController(
                new OrderService(orderRepository, stockRepository, loyaltyPointsRepository));
        this.stockService = new StockService(stockRepository);
        this.loyaltyService = new LoyaltyService(loyaltyPointsRepository);
    }

    @Override
    public void receiveStock(String productId, int quantity) {
        stockService.receive(productId, quantity);
    }

    @Override
    public String placeOrder(String customerId, String productId, int quantity, BigDecimal unitPrice) {
        return orderController.placeOrder(customerId, productId, quantity, unitPrice);
    }

    @Override
    public int availableStock(String productId) {
        return stockService.available(productId);
    }

    @Override
    public int pointsOf(String customerId) {
        return loyaltyService.balanceOf(customerId);
    }
}
