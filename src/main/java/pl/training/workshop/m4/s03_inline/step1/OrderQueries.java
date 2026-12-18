package pl.training.workshop.m4.s03_inline.step1;

import pl.training.workshop.m4.s03_inline.PlacedOrder;
import pl.training.workshop.m4.s03_inline.SettlementQuery;

/**
 * Krok 1: zmienna {@code paid} wklejona (⌥⌘N). Wyrażenie {@code order.isPaid()} nie ma skutków ubocznych
 * i było użyte raz, więc wklejenie niczego nie zmienia.
 *
 * <p>Samą metodę {@code isSettled} zostawiamy, choć ma jedną linię: jej nazwa jest jedynym miejscem, w którym
 * reguła „zamówienie rozliczone” ma nazwę.
 */
public class OrderQueries implements SettlementQuery {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderQueries() {
    }

    @Override
    public boolean isSettled(PlacedOrder order) {
        return order.isPaid();
    }
}
