package pl.training.workshop.m7.s08_design_by_contract.step2;

import static pl.training.workshop.m7.s08_design_by_contract.step2.Contracts.require;

import pl.training.workshop.m7.s08_design_by_contract.Stock;

/**
 * Krok 2: warunek wstępny {@code quantity > 0}. To już nie refaktoryzacja - wywołanie z ilością 0 albo ujemną,
 * które dotąd „działało”, teraz rzuca {@code IllegalArgumentException}. Osobny commit i osobny test.
 *
 * <p>Kontrola stoi na samym początku metody, przed jakąkolwiek zmianą pola: błędne wywołanie nie zostawia śladu.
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
        require(quantity > 0, "quantity must be positive");                          // warunek wstępny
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
