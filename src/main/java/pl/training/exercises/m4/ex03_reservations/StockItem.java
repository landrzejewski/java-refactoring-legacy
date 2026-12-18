package pl.training.exercises.m4.ex03_reservations;

import java.time.LocalDate;

/** Stan magazynowy towaru z datą przydatności. Kontrakt ćwiczenia - nie zmieniaj. */
public record StockItem(int sku, int onHand, LocalDate bestBefore) {
}
