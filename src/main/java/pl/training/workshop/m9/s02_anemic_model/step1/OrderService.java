package pl.training.workshop.m9.s02_anemic_model.step1;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/** Płatność i anulowanie: reguły etapów zamówienia zapisane poza zamówieniem, zmiana przez setStatus. */
public class OrderService {

    public void pay(Order order) {
        if (order.getStatus() != OrderStatus.OPEN) {
            throw new IllegalStateException("order " + order.getId() + " cannot be paid in status " + order.getStatus());
        }
        if (order.getLines().isEmpty()) {
            throw new IllegalStateException("order " + order.getId() + " has no lines");
        }
        order.setStatus(OrderStatus.PAID);
    }

    public void cancel(Order order) {
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("paid order " + order.getId() + " cannot be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
    }
}
