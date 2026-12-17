package pl.training.exercises.m9.ex01_store_modules.solution.ordering;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pl.training.exercises.m9.ex01_store_modules.OrderLine;
import pl.training.exercises.m9.ex01_store_modules.solution.catalog.Catalog;
import pl.training.exercises.m9.ex01_store_modules.solution.catalog.ProductOffer;

/** API modułu zamówień. Zamówienia są jego danymi: tylko on zna ich status. */
public final class Ordering {

    private static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("100.00");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("12.00");

    private final Catalog catalog;
    private final OrderRepository orders = new OrderRepository();

    public Ordering(Catalog catalog) {
        this.catalog = catalog;
    }

    public String place(String customer, List<OrderLine> lines) {
        if (lines.isEmpty()) {
            return "ERROR: puste zamowienie";
        }
        if (lines.stream().anyMatch(line -> line.quantity() <= 0)) {
            return "ERROR: niepoprawna ilosc";
        }
        Map<String, Integer> quantities = new LinkedHashMap<>();
        lines.forEach(line -> quantities.merge(line.sku(), line.quantity(), Integer::sum));
        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            Optional<ProductOffer> offer = catalog.offer(entry.getKey());
            if (offer.isEmpty()) {
                return "ERROR: nieznany produkt " + entry.getKey();
            }
            if (offer.get().available() < entry.getValue()) {
                return "ERROR: brak towaru " + entry.getKey() + " (dostepne " + offer.get().available() + ")";
            }
            items.add(new OrderItem(offer.get().sku(), offer.get().name(), entry.getValue(), offer.get().price()));
        }
        items.forEach(item -> catalog.take(item.sku(), item.quantity()));
        Order order = new Order(orders.nextId(), customer, items, shippingFor(items));
        orders.save(order);
        return order.id();
    }

    public String cancel(String orderId) {
        Optional<Order> found = orders.find(orderId);
        if (found.isEmpty()) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        Order order = found.get();
        if (order.status() == OrderStatus.CANCELLED) {
            return "ERROR: zamowienie juz anulowane";
        }
        if (order.status() == OrderStatus.INVOICED) {
            return "ERROR: zamowienie zafakturowane";
        }
        order.cancel();
        order.items().forEach(item -> catalog.putBack(item.sku(), item.quantity()));
        return "ANULOWANO " + orderId;
    }

    public Optional<OrderDetails> details(String orderId) {
        return orders.find(orderId).map(Ordering::toDetails);
    }

    public void markInvoiced(String orderId) {
        orders.find(orderId).ifPresent(Order::markInvoiced);
    }

    private static BigDecimal shippingFor(List<OrderItem> items) {
        BigDecimal goods = items.stream().map(OrderItem::value).reduce(BigDecimal.ZERO, BigDecimal::add);
        return goods.compareTo(FREE_SHIPPING_FROM) < 0 ? SHIPPING_FEE : BigDecimal.ZERO.setScale(2);
    }

    private static OrderDetails toDetails(Order order) {
        List<OrderDetails.Line> lines = order.items().stream()
                .map(item -> new OrderDetails.Line(item.name(), item.quantity(), item.unitPrice()))
                .toList();
        return new OrderDetails(order.id(), order.customer(), lines, order.shipping(),
                order.status() == OrderStatus.CANCELLED);
    }
}
