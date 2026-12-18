package pl.training.workshop.m7.s08_design_by_contract;

/**
 * Przewidziany wynik rezerwacji: w magazynie jest za mało sztuk (slajd 7.8, „Naruszenie kontraktu a przewidziany
 * wynik operacji”). To nie jest błąd programisty: klient nie wie, ile sztuk zostało, dopóki nie spróbuje.
 * Dlatego to wyjątek dziedzinowy, a nie {@code IllegalArgumentException}.
 *
 * <p>Typ leży w pakiecie sceny, bo testy muszą go znać we wszystkich wariantach. Warianty start-step2 go nie
 * używają, korzystają z niego dopiero od kroku 3.
 */
public class InsufficientStock extends RuntimeException {
    private final String sku;
    private final int available;
    private final int requested;

    public InsufficientStock(String sku, int available, int requested) {
        super("not enough stock for " + sku + ": available " + available + ", requested " + requested);
        this.sku = sku;
        this.available = available;
        this.requested = requested;
    }

    public String sku() {
        return sku;
    }

    public int available() {
        return available;
    }

    public int requested() {
        return requested;
    }
}
