package pl.training.exercises.m2.ex04_stock_reservation.solution;

/**
 * Reguła rezerwacji jako czyste obliczenie: czy można zarezerwować, ile zostanie i czy to niski stan.
 * Granice (dokładnie cały stan, próg 5) mają testy jednostkowe.
 */
public final class ReservationRules {
    static final int LOW_STOCK_BELOW = 5;

    /** Wynik reguły: komunikat błędu albo {@code null}, stan po rezerwacji i flaga niskiego stanu. */
    public record Outcome(String error, int remaining, boolean lowStock) {
        public boolean accepted() {
            return error == null;
        }
    }

    public Outcome reserve(String sku, int available, int requested) {
        if (available < requested) {
            return new Outcome("insufficient stock " + sku + " (" + available + ")", available, false);
        }
        int remaining = available - requested;
        return new Outcome(null, remaining, remaining < LOW_STOCK_BELOW);
    }
}
