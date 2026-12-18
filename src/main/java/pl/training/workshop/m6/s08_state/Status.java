package pl.training.workshop.m6.s08_state;

/**
 * Stabilny kontrakt: status rezerwacji zapisywany w bazie i pokazywany na zewnątrz.
 *
 * <p>Zostaje także po wprowadzeniu wzorca Stan: obiekty stanów są szczegółem wewnętrznym
 * {@code Reservation}, a ten typ jest trwałym formatem, którego refaktoryzacja nie zmienia.
 */
public enum Status { NEW, PAID, USED, EXPIRED, CANCELLED }
