package pl.training.exercises.m5.ex05_stock_availability;

import java.util.List;

/** Kontrakt ćwiczenia: rezerwacja towaru dla zamówienia. Implementuje go {@code StockReservationService}. */
public interface ReservationOperations {
    ReservationResult reserve(String orderId, List<ReservationLine> lines);
}
