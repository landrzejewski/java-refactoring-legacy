package pl.training.workshop.m2.s05_test_doubles;

/** Próba zapisu zamówienia o identyfikatorze, który już istnieje. Nie zmieniaj. */
public class DuplicateOrderException extends RuntimeException {
    public DuplicateOrderException(OrderId id) {
        super("Order " + id.value() + " already exists");
    }
}
