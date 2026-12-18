package pl.training.exercises.m5.ex05_stock_availability.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex05_stock_availability.ReservationLine;
import pl.training.exercises.m5.ex05_stock_availability.ReservationOperations;
import pl.training.exercises.m5.ex05_stock_availability.ReservationResult;

/**
 * Rozwiązanie: rezerwacja zależy od roli {@link StockAvailability}, a nie od klasy {@code Warehouse}. W teście
 * wystarcza fake z dwiema metodami.
 *
 * <p>Zmiana typu parametru konstruktora zmienia jego deskryptor. Gdyby serwis był w bibliotece, stary konstruktor
 * {@code StockReservationService(Warehouse)} zostałby jako przestarzały i delegował do nowego.
 */
public class StockReservationService implements ReservationOperations {
    private final StockAvailability stock;

    /** Punkt wejścia używany przez testy - przyjmuje także {@code Warehouse}, bo magazyn pełni tę rolę. */
    public StockReservationService(StockAvailability stock) {
        this.stock = stock;
    }

    @Override
    public ReservationResult reserve(String orderId, List<ReservationLine> lines) {
        List<String> missing = new ArrayList<>();
        for (ReservationLine line : lines) {
            if (!stock.hasAtLeast(line.sku(), line.quantity())) {
                missing.add(line.sku());
            }
        }
        if (!missing.isEmpty()) {
            return new ReservationResult(false, missing);
        }
        for (ReservationLine line : lines) {
            stock.reserve(orderId, line.sku(), line.quantity());
        }
        return new ReservationResult(true, List.of());
    }
}
