package pl.training.exercises.m4.ex03_reservations;

/** Pozycja zamówienia. Uwaga: {@code sku()} zwraca {@code int}. Kontrakt ćwiczenia - nie zmieniaj. */
public record OrderItem(int sku, int quantity) {
}
