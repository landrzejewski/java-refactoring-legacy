package pl.training.exercises.m2.ex04_stock_reservation;

/**
 * Kontrakt ćwiczenia: punkt końcowy magazynu, np. {@code RESERVE;A-100;3}. Odpowiedź {@code OK <id> <zostało>}
 * albo {@code ERR <powód>}. Nie zmieniaj.
 */
public interface WarehouseRequests {
    String handle(String request);
}
