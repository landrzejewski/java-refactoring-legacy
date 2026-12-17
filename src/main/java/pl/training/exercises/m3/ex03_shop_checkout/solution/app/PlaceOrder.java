package pl.training.exercises.m3.ex03_shop_checkout.solution.app;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Order;
import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.OrderLine;
import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Product;

/** Przypadek użycia: złożenie zamówienia. Zna tylko porty, nie wie nic o bazie i poczcie. */
public final class PlaceOrder {

    public static final class UnknownProductException extends RuntimeException {

        private final String sku;

        UnknownProductException(String sku) {
            super("Brak produktu " + sku);
            this.sku = sku;
        }

        public String sku() {
            return sku;
        }
    }

    private final ProductCatalog catalog;
    private final OrderStore orders;
    private final CustomerNotifier notifier;

    public PlaceOrder(ProductCatalog catalog, OrderStore orders, CustomerNotifier notifier) {
        this.catalog = catalog;
        this.orders = orders;
        this.notifier = notifier;
    }

    public PlacedOrder place(PlaceOrderCommand command) {
        List<OrderLine> lines = new ArrayList<>();
        for (PlaceOrderCommand.Item item : command.items()) {
            Product product = catalog.find(item.sku()).orElseThrow(() -> new UnknownProductException(item.sku()));
            lines.add(new OrderLine(product, item.quantity()));
        }
        Order order = new Order(lines);
        String number = orders.save(command.email(), order);
        PlacedOrder placed = new PlacedOrder(number, command.email(), order);
        notifier.orderPlaced(placed);
        return placed;
    }
}
