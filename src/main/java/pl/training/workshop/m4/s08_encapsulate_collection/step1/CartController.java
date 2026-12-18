package pl.training.workshop.m4.s08_encapsulate_collection.step1;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;

/** Start: koszyk zmienia listę pozycji zamówienia z zewnątrz i sam pilnuje blokady po wysyłce. */
public class CartController {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartController() {
    }

    public void addItem(Order order, OrderLine line) {
        if (order.isShipped()) {
            throw new IllegalStateException("zamówienie " + order.id() + " zostało już wysłane");
        }
        order.lines().add(line);
        order.recalculateTotal();
    }

    public void removeItem(Order order, String sku) {
        if (order.isShipped()) {
            throw new IllegalStateException("zamówienie " + order.id() + " zostało już wysłane");
        }
        order.lines().removeIf(line -> line.sku().equals(sku));
        order.recalculateTotal();
    }
}
