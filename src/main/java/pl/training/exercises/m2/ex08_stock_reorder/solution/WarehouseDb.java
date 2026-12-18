package pl.training.exercises.m2.ex08_stock_reorder.solution;

import java.util.List;

import pl.training.exercises.m2.ex08_stock_reorder.StockLevel;

/** Produkcyjna baza magazynu. Poza produkcją konstruktor zgłasza wyjątek. */
public class WarehouseDb implements StockSource {
    public WarehouseDb() {
        throw new IllegalStateException("No connection to warehouse database");
    }

    @Override
    public List<StockLevel> levels() {
        throw new IllegalStateException("No connection to warehouse database");
    }
}
