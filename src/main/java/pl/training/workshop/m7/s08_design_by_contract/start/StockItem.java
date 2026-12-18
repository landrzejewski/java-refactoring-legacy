package pl.training.workshop.m7.s08_design_by_contract.start;

import pl.training.workshop.m7.s08_design_by_contract.Stock;

/**
 * Start: pozycja magazynowa bez żadnych kontroli kontraktu.
 *
 * <p>Ujemna ilość po cichu ZWIĘKSZA stan (rezerwacja -3 dodaje trzy sztuki). Za duża ilość rzuca ogólny
 * {@code RuntimeException}, ale dopiero PO zmianie pola, więc obiekt zostaje z ujemnym stanem. Klient nie wie,
 * czy dostał błąd swojego wywołania, czy przewidziany wynik „za mało towaru”.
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
