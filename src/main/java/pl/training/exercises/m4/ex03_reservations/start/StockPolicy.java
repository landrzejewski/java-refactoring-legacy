package pl.training.exercises.m4.ex03_reservations.start;

import java.time.LocalDate;

import pl.training.exercises.m4.ex03_reservations.ReorderPolicy;
import pl.training.exercises.m4.ex03_reservations.StockItem;

/** Zamawianie towaru u dostawcy. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class StockPolicy implements ReorderPolicy {

    public StockPolicy() {
    }

    @Override
    public boolean needsReorder(StockItem item, LocalDate today) {
        boolean low = isLowStock(item, today);
        return low;
    }

    protected boolean isLowStock(StockItem item, LocalDate today) {
        return item.onHand() < 10;
    }
}
