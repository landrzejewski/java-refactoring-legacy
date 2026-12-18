package pl.training.exercises.m4.ex03_reservations.solution;

import java.time.LocalDate;

import pl.training.exercises.m4.ex03_reservations.StockItem;

/** Towar z krótką datą: zamawiamy też wtedy, gdy zostały mniej niż 3 dni przydatności. */
public class PerishableStockPolicy extends StockPolicy {

    public PerishableStockPolicy() {
    }

    @Override
    protected boolean isLowStock(StockItem item, LocalDate today) {
        return item.onHand() < 10 || item.bestBefore().isBefore(today.plusDays(3));
    }
}
