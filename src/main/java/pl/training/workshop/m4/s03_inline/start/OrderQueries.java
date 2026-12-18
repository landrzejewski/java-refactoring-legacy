package pl.training.workshop.m4.s03_inline.start;

import pl.training.workshop.m4.s03_inline.PlacedOrder;
import pl.training.workshop.m4.s03_inline.SettlementQuery;

/** Start: zmienna {@code paid} nie mówi nic ponad wyrażenie, które przechowuje. */
public class OrderQueries implements SettlementQuery {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderQueries() {
    }

    @Override
    public boolean isSettled(PlacedOrder order) {
        boolean paid = order.isPaid();
        return paid;
    }
}
