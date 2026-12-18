package pl.training.workshop.m7.s08_design_by_contract.step4;

import static pl.training.workshop.m7.s08_design_by_contract.step4.Contracts.ensure;
import static pl.training.workshop.m7.s08_design_by_contract.step4.Contracts.require;

import pl.training.workshop.m7.s08_design_by_contract.InsufficientStock;
import pl.training.workshop.m7.s08_design_by_contract.Stock;

/**
 * Krok 4: warunek końcowy - stan spada dokładnie o zarezerwowaną ilość. Kolejność kontroli jak na slajdzie 7.8:
 * warunek wstępny, niezmiennik (przed przypisaniem), warunek końcowy (po przypisaniu, inaczej się nie da).
 *
 * <p>Dla poprawnych danych zachowanie jest takie jak w kroku 3. To czysta refaktoryzacja.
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
        int previous = available;
        int next = previous - quantity;
        ensure(next >= 0, "available must not be negative");                         // niezmiennik, przed przypisaniem
        available = next;
        ensure(available == previous - quantity, "available must drop by quantity"); // warunek końcowy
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
