package pl.training.workshop.m6.s02_polymorphism;

/**
 * Stabilny kontrakt sceny s02: wiersz z bazy repertuaru, z którego powstaje seans.
 *
 * <p>Znaczenie {@code value} zależy od rodzaju: REGULAR i PREMIERE - długość filmu w minutach,
 * MARATHON - liczba filmów. Ten wiersz zostaje taki, jaki jest (to format danych z zewnątrz);
 * refaktoryzacja porządkuje tylko to, co powstaje z niego w kodzie.
 * Test równoważności podaje wiersze każdemu wariantowi przez {@code Screening.fromRow}.
 */
public record ScreeningRow(String kind, String title, int value) {
}
