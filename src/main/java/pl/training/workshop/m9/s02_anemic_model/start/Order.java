package pl.training.workshop.m9.s02_anemic_model.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/**
 * Start: model anemiczny (Fowler, „AnemicDomainModel”). Zamówienie ma tylko pola i metody dostępowe,
 * a reguły leżą w {@link CheckoutService}, {@link AdminPanel}, {@link ImportService} i {@link OrderService} -
 * każda usługa pilnuje ich inaczej albo wcale. {@link #getLines()} oddaje wewnętrzną listę, więc każdy może
 * dopisać pozycję z pominięciem reguł.
 */
public class Order {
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
