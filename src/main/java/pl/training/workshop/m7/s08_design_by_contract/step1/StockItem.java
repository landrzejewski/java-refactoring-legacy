package pl.training.workshop.m7.s08_design_by_contract.step1;

import pl.training.workshop.m7.s08_design_by_contract.Stock;

/**
 * Krok 1: pomocnik {@link Contracts} jest gotowy, ale {@code reserve} jeszcze go nie używa.
 *
 * <p>Zachowanie bez zmian: ujemna ilość nadal zwiększa stan, a za duża ilość nadal psuje pole przed wyjątkiem.
 */
public class StockItem implements Stock {
    private final String sku;
    private int available;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public StockItem(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }

    @Override
    public void reserve(int quantity) {
        available = available - quantity;
        if (available < 0) {
            throw new RuntimeException("not enough stock for " + sku);
        }
    }

    @Override
    public int available() {
        return available;
    }

    @Override
    public String sku() {
        return sku;
    }
}
