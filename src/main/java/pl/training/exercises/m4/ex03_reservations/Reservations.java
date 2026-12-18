package pl.training.exercises.m4.ex03_reservations;

import java.util.List;

/** Kontrakt ćwiczenia: rezerwacje towaru pod zamówienia. Nie zmieniaj. */
public interface Reservations {
    void reserve(OrderItem item);

    void cancel(OrderItem item);

    List<Integer> reservedSkus();
}
