package pl.training.workshop.m6.s08_observer;

/**
 * Kontrakt sceny: realizacja zamówienia. Testy dostają ją od korzenia kompozycji {@code ShopAssembly}
 * każdego wariantu. Nie zmieniaj go.
 */
public interface OrderCompletion {
    void complete(Order order);
}
