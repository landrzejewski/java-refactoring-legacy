package pl.training.exercises.m5.ex00a_archived_order.solution;

import pl.training.exercises.m5.ex00a_archived_order.Courier;

/** Zleca kurierowi odbiór zamówienia i oznacza je jako wysłane. */
public class ShippingService {
    private final Courier courier;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingService(Courier courier) {
        this.courier = courier;
    }

    public void ship(Order order) {
        if (order.isShipped()) {
            throw new IllegalStateException("order " + order.number() + " already shipped");
        }
        courier.pickUp(order.number(), order.address());
        order.markShipped();
    }
}
