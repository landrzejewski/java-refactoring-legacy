package pl.training.exercises.m3.ex02e_ship_order;

/**
 * Kontrakt ćwiczenia: nadanie paczki. Wynik {@code "<zamówienie> SHIPPED <numer listu>"} albo
 * {@code "<zamówienie> FAILED <powód>"}. Pusty adres: {@code IllegalArgumentException("address required")}.
 * Nie zmieniaj.
 */
public interface Shipping {
    String ship(String orderId, String address);
}
