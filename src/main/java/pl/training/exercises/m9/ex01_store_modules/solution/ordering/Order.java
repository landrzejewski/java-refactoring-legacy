package pl.training.exercises.m9.ex01_store_modules.solution.ordering;

import java.math.BigDecimal;
import java.util.List;

final class Order {

    private final String id;
    private final String customer;
    private final List<OrderItem> items;
    private final BigDecimal shipping;
    private OrderStatus status = OrderStatus.NEW;

    Order(String id, String customer, List<OrderItem> items, BigDecimal shipping) {
        this.id = id;
        this.customer = customer;
        this.items = List.copyOf(items);
        this.shipping = shipping;
    }

    void cancel() {
        status = OrderStatus.CANCELLED;
    }

    void markInvoiced() {
        status = OrderStatus.INVOICED;
    }

    String id() {
        return id;
    }

    String customer() {
        return customer;
    }

    List<OrderItem> items() {
        return items;
    }

    BigDecimal shipping() {
        return shipping;
    }

    OrderStatus status() {
        return status;
    }
}
