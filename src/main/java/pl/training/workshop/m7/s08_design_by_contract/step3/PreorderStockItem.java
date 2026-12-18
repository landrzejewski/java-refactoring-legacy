package pl.training.workshop.m7.s08_design_by_contract.step3;

import pl.training.workshop.m7.s08_design_by_contract.PreorderStock;

/**
 * Przedsprzedaż: sztuki ponad stan nie są błędem, tylko trafiają na listę oczekujących.
 *
 * <p>Podklasa przyjmuje więcej wywołań niż klasa bazowa (osłabia wymaganie wobec klienta), ale musi zachować
 * niezmiennik bazy: {@code available() >= 0} (zasada podstawienia Liskov, slajd 7.8). Dlatego bierze ze stanu
 * najwyżej tyle, ile jest, a resztę zapisuje w {@code backordered}, zamiast odejmować całą ilość.
 */
public class PreorderStockItem extends StockItem implements PreorderStock {
    private int backordered;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PreorderStockItem(String sku, int available) {
        super(sku, available);
    }

    @Override
    public void reserve(int quantity) {
        int missing = quantity - available();
        if (missing > 0) {
            backordered += missing;
            quantity -= missing;
            if (quantity == 0) {
                return;
            }
        }
        super.reserve(quantity);
    }

    @Override
    public int backordered() {
        return backordered;
    }
}
