package pl.training.workshop.m9.s02_anemic_model.start;

import java.math.BigDecimal;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/** Koszyk w sklepie internetowym: jedyne wejście, które pilnuje wszystkich reguł dodawania pozycji. */
public class CheckoutService {
    private final OrderRepository repository;

    public CheckoutService(OrderRepository repository) {
        this.repository = repository;
    }

    public void addProduct(Order order, String sku, int quantity, BigDecimal unitPrice) {
        if (order.getStatus() != OrderStatus.OPEN) {
            throw new IllegalStateException("order " + order.getId() + " is not open");
        }
        if (order.getLines().size() >= 20) {
            throw new IllegalStateException("order " + order.getId() + " cannot have more than 20 lines");
        }
        order.getLines().add(new OrderLine(sku, quantity, unitPrice));
        order.setTotal(order.getTotal().add(unitPrice.multiply(BigDecimal.valueOf(quantity))));
    }

    /** Sprawdza zamówienie i, jeśli jest kompletne, zapisuje je. Zwraca, czy zapisało. */
    public boolean validateAndSave(Order order) {
        if (order.getStatus() != OrderStatus.OPEN || order.getLines().isEmpty()) {
            return false;
        }
        repository.save(order);
        return true;
    }
}
