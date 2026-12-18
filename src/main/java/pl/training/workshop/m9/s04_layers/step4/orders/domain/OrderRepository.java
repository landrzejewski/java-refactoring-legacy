package pl.training.workshop.m9.s04_layers.step4.orders.domain;

/**
 * Repozytorium zamówień - interfejs należy do dziedziny, implementacja do infrastruktury
 * (odwrócenie zależności, slajd 9.4). Dziedzinę można teraz testować bez bazy.
 */
public interface OrderRepository {
    String nextId();

    void save(Order order);
}
