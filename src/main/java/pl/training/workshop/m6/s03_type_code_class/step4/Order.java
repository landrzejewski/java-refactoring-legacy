package pl.training.workshop.m6.s03_type_code_class.step4;

/**
 * Krok 4: zamówienie przechowuje status jako typ. Etykieta przeniesiona do {@link OrderStatus}, więc
 * {@code switch} po liczbach zniknął.
 */
public class Order {
    private final String id;
    private OrderStatus status;

    public Order(String id, OrderStatus status) {
        this.id = id;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public OrderStatus status() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
