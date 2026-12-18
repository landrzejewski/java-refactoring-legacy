package pl.training.workshop.m4.s08_encapsulate_collection.step2;

import pl.training.workshop.m4.s08_encapsulate_collection.OrderLine;

/** Krok 2: koszyk wydaje zamówieniu polecenia. Blokadę po wysyłce i sumę pilnuje teraz {@code Order}. */
public class CartController {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartController() {
    }

    public void addItem(Order order, OrderLine line) {
        order.addLine(line);
    }

    public void removeItem(Order order, String sku) {
        order.removeLine(sku);
    }
}
