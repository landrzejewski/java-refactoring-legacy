package pl.training.exercises.m5.ex05_stock_availability.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex05_stock_availability.ReservationLine;
import pl.training.exercises.m5.ex05_stock_availability.ReservationOperations;
import pl.training.exercises.m5.ex05_stock_availability.ReservationResult;

/**
 * Rezerwacja towaru „wszystko albo nic”. Zależy od całej klasy {@code Warehouse}, choć woła tylko
 * {@code available} i {@code reserve}: test serwisu musi budować prawdziwy magazyn z zegarem i dziennikiem.
 */
public class StockReservationService implements ReservationOperations {
    private final Warehouse warehouse;

    /** Punkt wejścia używany przez testy - nie zmieniaj go (przekazywany jest obiekt {@code Warehouse}). */
    public StockReservationService(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    @Override
    public ReservationResult reserve(String orderId, List<ReservationLine> lines) {
        List<String> missing = new ArrayList<>();
        for (ReservationLine line : lines) {
            if (warehouse.available(line.sku()) < line.quantity()) {
                missing.add(line.sku());
            }
        }
        if (!missing.isEmpty()) {
            return new ReservationResult(false, missing);
        }
        for (ReservationLine line : lines) {
            warehouse.reserve(orderId, line.sku(), line.quantity());
        }
        return new ReservationResult(true, List.of());
    }
}
