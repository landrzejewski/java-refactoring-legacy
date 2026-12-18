package pl.training.workshop.m7.s08_design_by_contract.step3;

import static pl.training.workshop.m7.s08_design_by_contract.step3.Contracts.ensure;
import static pl.training.workshop.m7.s08_design_by_contract.step3.Contracts.require;

import pl.training.workshop.m7.s08_design_by_contract.InsufficientStock;
import pl.training.workshop.m7.s08_design_by_contract.Stock;

/**
 * Krok 3: „za mało towaru” to przewidziany wynik ({@link InsufficientStock}), a niezmiennik nowego stanu
 * sprawdzamy PRZED przypisaniem pola.
 *
 * <p>To też zmiana zachowania (inny typ wyjątku, stan bez zmian po odmowie), więc osobny commit i osobny test.
 * Kontrola {@code ensure(next >= 0)} przy poprawnym kodzie nigdy nie zadziała. Złapie błąd, który ktoś
 * wprowadzi później, w chwili jego powstania.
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
        if (quantity > available) {
            throw new InsufficientStock(sku, available, quantity);                   // przewidziany wynik
        }
        int next = available - quantity;
        ensure(next >= 0, "available must not be negative");                         // niezmiennik, przed przypisaniem
        available = next;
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
