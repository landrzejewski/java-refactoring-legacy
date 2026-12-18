package pl.training.workshop.m9.s02_anemic_model.step2;

import java.math.BigDecimal;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/** Panel administracyjny: obsługa dopisuje pozycję na prośbę klienta. Sprawdza tylko, czy zamówienie nie jest anulowane. */
public class AdminPanel {

    public void addLine(Order order, String sku, int quantity, BigDecimal unitPrice) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("order " + order.getId() + " is cancelled");
        }
        order.getLines().add(new OrderLine(sku, quantity, unitPrice));
        order.setTotal(order.getTotal().add(unitPrice.multiply(BigDecimal.valueOf(quantity))));
    }
}
