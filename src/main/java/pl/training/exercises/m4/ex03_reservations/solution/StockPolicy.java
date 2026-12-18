package pl.training.exercises.m4.ex03_reservations.solution;

import java.time.LocalDate;

import pl.training.exercises.m4.ex03_reservations.ReorderPolicy;
import pl.training.exercises.m4.ex03_reservations.StockItem;

/**
 * Rozwiązanie: zmienna {@code low} wklejona. Metoda {@code isLowStock} zostaje, bo nadpisuje ją
 * {@link PerishableStockPolicy} - wklejenie wersji bazowej odebrałoby towarom krótkoterminowym ich regułę.
 */
public class StockPolicy implements ReorderPolicy {

    public StockPolicy() {
    }

    @Override
    public boolean needsReorder(StockItem item, LocalDate today) {
        return isLowStock(item, today);
    }

    protected boolean isLowStock(StockItem item, LocalDate today) {
        return item.onHand() < 10;
    }
}
