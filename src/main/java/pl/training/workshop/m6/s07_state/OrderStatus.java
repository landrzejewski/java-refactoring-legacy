package pl.training.workshop.m6.s07_state;

/**
 * Etap zamówienia widziany z zewnątrz: zapisywany w bazie i zwracany przez API.
 * To trwały format, więc zostaje bez zmian także po wprowadzeniu wzorca Stan -
 * obiekty stanów są szczegółem wewnętrznym zamówienia.
 */
public enum OrderStatus {
    NEW, PAID, SHIPPED, CANCELLED
}
