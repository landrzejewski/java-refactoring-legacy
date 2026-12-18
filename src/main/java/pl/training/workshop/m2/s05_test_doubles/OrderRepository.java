package pl.training.workshop.m2.s05_test_doubles;

/**
 * Zamówienia sklepu - zależność ZARZĄDZANA: korzysta z niej tylko ta aplikacja, więc w testach sprawdza się ją
 * przez stan (fake), a nie przez oczekiwane wywołania (Khorikov, slajd 2.5). Nie zmieniaj.
 */
public interface OrderRepository {
    /** Następny wolny identyfikator: ZAM-(liczba zapisanych + 1). */
    OrderId nextId();

    /** Zapisuje zamówienie; identyfikator już zapisany kończy się {@link DuplicateOrderException}. */
    void save(Order order);

    /** Zapisane zamówienie albo {@code null}. */
    Order find(OrderId id);
}
