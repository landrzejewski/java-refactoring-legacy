package pl.training.exercises.m7.ex01_low_stock_alert;

import java.util.List;

/**
 * Baza magazynu. Konstruktor bez parametrów łączy się z serwerem produkcyjnym, więc poza produkcją rzuca
 * wyjątek. Konstruktor z listą tworzy bazę w pamięci dla testów. Nie zmieniaj.
 */
public class WarehouseDb {
    private final List<StockLevel> levels;

    public WarehouseDb() {
        throw new IllegalStateException("cannot connect to warehouse database jdbc:postgresql://wms.shop.example/wms");
    }

    public WarehouseDb(List<StockLevel> levels) {
        this.levels = List.copyOf(levels);
    }

    public List<StockLevel> levels() {
        return levels;
    }
}
