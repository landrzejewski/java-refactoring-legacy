package pl.training.workshop.m8.s01b_strangler_fig.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import pl.training.workshop.m8.s01b_strangler_fig.OrderRow;
import pl.training.workshop.m8.s01b_strangler_fig.Request;
import pl.training.workshop.m8.s01b_strangler_fig.ShopApi;
import pl.training.workshop.m8.s01b_strangler_fig.ShopDatabase;

/**
 * Nowa obsługa zamówień, przejmowana operacja po operacji (pionowe wycinki). Pracuje na tych samych danych
 * co stary system i zwraca odpowiedzi w jego formacie, bo klienci nie wiedzą o migracji.
 */
final class OrdersV2Api implements ShopApi {
    /** Rabat ilościowy od 11 sztuk - reguła odkryta w starym kodzie, nieopisana w specyfikacji. */
    private static final BigDecimal QUANTITY_DISCOUNT = new BigDecimal("0.95");

    private final ShopDatabase db;

    OrdersV2Api(ShopDatabase db) {
        this.db = db;
    }

    @Override
    public String handle(Request request) {
        db.logAccess("orders-v2", request.operation());
        return switch (request.operation()) {
            case "placeOrder" -> placeOrder(request);
            case "orderStatus" -> orderStatus(request);
            default -> "ERR unknown operation " + request.operation();
        };
    }

    private String placeOrder(Request request) {
        String customer = request.param("customer");
        if (customer == null || customer.isBlank()) {
            return "ERR missing customer";
        }
        String sku = request.param("sku");
        BigDecimal price = db.price(sku);
        if (price == null) {
            return "ERR unknown product " + sku;
        }
        int quantity = Integer.parseInt(request.params().getOrDefault("qty", "0"));
        if (quantity <= 0) {
            return "ERR empty order";
        }
        BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
        if (quantity > 10) {
            total = total.multiply(QUANTITY_DISCOUNT);
        }
        total = total.setScale(2, RoundingMode.HALF_UP);
        String id = db.nextOrderId();
        db.save(new OrderRow(id, customer, sku, quantity, total, "NEW"));
        return "OK " + id + " " + total.toPlainString();
    }

    private String orderStatus(Request request) {
        Optional<OrderRow> row = db.order(request.param("id"));
        if (row.isEmpty()) {
            return "ERR unknown order " + request.param("id");
        }
        OrderRow order = row.get();
        return order.id() + ";" + order.status() + ";" + order.total().setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
