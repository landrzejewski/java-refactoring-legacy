package pl.training.exercises.m9.ex02_order_aggregate.solution;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Korzeń agregatu. Pozycje zmienia się tylko przez jego operacje, więc po każdej z nich obowiązują reguły:
 * najwyżej 5 pozycji, ilość 1-100, dodatnia cena, brak zmian po zatwierdzeniu. Suma zawsze wynika z pozycji.
 */
public final class PurchaseOrder {

    static final int MAX_LINES = 5;
    static final Money MINIMUM_VALUE = Money.of("50.00");

    private final String id;
    private final String customer;
    private final Map<String, OrderLine> lines = new LinkedHashMap<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public PurchaseOrder(String id, String customer) {
        this.id = id;
        this.customer = customer;
    }

    public void add(String sku, Quantity quantity, Money unitPrice) {
        if (!unitPrice.isPositive()) {
            throw new OrderRejected("cena musi byc dodatnia");
        }
        requireDraft();
        OrderLine existing = lines.get(sku);
        if (existing != null) {
            lines.put(sku, existing.increasedBy(quantity, unitPrice));
            return;
        }
        if (lines.size() >= MAX_LINES) {
            throw new OrderRejected("limit " + MAX_LINES + " pozycji");
        }
        lines.put(sku, new OrderLine(sku, quantity, unitPrice));
    }

    public void changeQuantity(String sku, Quantity quantity) {
        requireDraft();
        lines.put(sku, line(sku).withQuantity(quantity));
    }

    public void remove(String sku) {
        requireDraft();
        lines.remove(line(sku).sku());
    }

    public void confirm() {
        requireDraft();
        if (lines.isEmpty()) {
            throw new OrderRejected("puste zamowienie");
        }
        if (total().isLessThan(MINIMUM_VALUE)) {
            throw new OrderRejected("minimalna wartosc " + MINIMUM_VALUE);
        }
        status = OrderStatus.CONFIRMED;
    }

    public Money total() {
        return lines.values().stream().map(OrderLine::value).reduce(Money.ZERO, Money::plus);
    }

    public List<OrderLine> lines() {
        return List.copyOf(lines.values());
    }

    public String id() {
        return id;
    }

    public String customer() {
        return customer;
    }

    public OrderStatus status() {
        return status;
    }

    private OrderLine line(String sku) {
        OrderLine line = lines.get(sku);
        if (line == null) {
            throw new OrderRejected("brak pozycji " + sku);
        }
        return line;
    }

    private void requireDraft() {
        if (status == OrderStatus.CONFIRMED) {
            throw new OrderRejected("zamowienie zatwierdzone");
        }
    }
}
