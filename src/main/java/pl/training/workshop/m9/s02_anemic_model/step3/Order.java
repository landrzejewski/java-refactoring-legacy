package pl.training.workshop.m9.s02_anemic_model.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/**
 * Krok 3: wszystkie trzy wejścia (koszyk, panel administracyjny, import) dodają pozycje przez {@link #addLine}.
 * To już nie refaktoryzacja: panel i import zaczynają przestrzegać reguł, których wcześniej nie znały.
 */
public class Order {
    private static final int MAX_LINES = 20;

    private final String id;
    private final String customerId;
    private final List<OrderLine> lines = new ArrayList<>();
    private OrderStatus status = OrderStatus.OPEN;
    private BigDecimal total = BigDecimal.ZERO;

    public Order(String id, String customerId) {
        this.id = id;
        this.customerId = customerId;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    /** Dodaje pozycję po sprawdzeniu wszystkich reguł. Kolejność sprawdzeń decyduje o zgłaszanym błędzie. */
    public void addLine(String sku, int quantity, BigDecimal unitPrice) {
        if (status != OrderStatus.OPEN) {
            throw new IllegalStateException("order " + id + " is not open");
        }
        if (lines.size() >= MAX_LINES) {
            throw new IllegalStateException("order " + id + " cannot have more than " + MAX_LINES + " lines");
        }
        lines.add(new OrderLine(sku, quantity, unitPrice));
        total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
