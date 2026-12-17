package pl.training.exercises.m9.ex02_order_aggregate.solution;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import pl.training.exercises.m9.ex02_order_aggregate.OrderDesk;

/** Warstwa aplikacji: znajduje agregat, prosi go o operację i tłumaczy odmowę na odpowiedź. Nie ma reguł. */
public class PurchaseOrderService implements OrderDesk {

    private final Map<String, PurchaseOrder> orders = new LinkedHashMap<>();

    @Override
    public String open(String customer) {
        PurchaseOrder order = new PurchaseOrder("PO-" + (orders.size() + 1), customer);
        orders.put(order.id(), order);
        return order.id();
    }

    @Override
    public String addItem(String orderId, String sku, int quantity, BigDecimal unitPrice) {
        return change(orderId, order -> order.add(sku, Quantity.of(quantity), new Money(unitPrice)));
    }

    @Override
    public String changeQuantity(String orderId, String sku, int quantity) {
        return change(orderId, order -> order.changeQuantity(sku, Quantity.of(quantity)));
    }

    @Override
    public String removeItem(String orderId, String sku) {
        return change(orderId, order -> order.remove(sku));
    }

    @Override
    public String confirm(String orderId) {
        String result = change(orderId, PurchaseOrder::confirm);
        return result.equals("OK") ? "ZATWIERDZONO " + orderId + " razem " + orders.get(orderId).total() : result;
    }

    @Override
    public String summary(String orderId) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return unknown(orderId);
        }
        String lines = order.lines().isEmpty() ? "brak pozycji" : order.lines().stream()
                .map(line -> line.sku() + " x" + line.quantity() + " po " + line.unitPrice())
                .collect(Collectors.joining(", "));
        return order.id() + " " + order.customer() + " " + order.status().label() + ": " + lines
                + "; razem " + order.total();
    }

    private String change(String orderId, Consumer<PurchaseOrder> operation) {
        PurchaseOrder order = orders.get(orderId);
        if (order == null) {
            return unknown(orderId);
        }
        try {
            operation.accept(order);
            return "OK";
        } catch (OrderRejected rejected) {
            return "ERROR: " + rejected.getMessage();
        }
    }

    private static String unknown(String orderId) {
        return "ERROR: nieznane zamowienie " + orderId;
    }
}
