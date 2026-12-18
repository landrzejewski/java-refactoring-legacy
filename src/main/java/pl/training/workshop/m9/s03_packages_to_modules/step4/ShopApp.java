package pl.training.workshop.m9.s03_packages_to_modules.step4;

import java.math.BigDecimal;

import pl.training.workshop.m9.s03_packages_to_modules.ProductId;
import pl.training.workshop.m9.s03_packages_to_modules.Shop;
import pl.training.workshop.m9.s03_packages_to_modules.step4.inventory.Inventory;
import pl.training.workshop.m9.s03_packages_to_modules.step4.loyalty.Loyalty;
import pl.training.workshop.m9.s03_packages_to_modules.step4.orders.OrderController;

/**
 * Składanie aplikacji (composition root). Leży w pakiecie głównym wariantu, więc nie należy do żadnego modułu.
 * Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link Shop}.
 *
 * <p>Krok 4: aplikacja widzi już tylko wejścia modułów ({@code Inventory}, {@code Loyalty},
 * {@code OrderController}) - repozytoriów i klas modelu nie da się stąd nawet utworzyć.
 */
public final class ShopApp implements Shop {
    private final OrderController orderController;
    private final Inventory inventory;
    private final Loyalty loyalty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopApp() {
        this.inventory = new Inventory();
        this.loyalty = new Loyalty();
        this.orderController = new OrderController(inventory, loyalty);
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
