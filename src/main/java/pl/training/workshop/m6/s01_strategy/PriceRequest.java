package pl.training.workshop.m6.s01_strategy;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny s01: jedno zapytanie o cenę biletu, wspólne dla {@code start} i wszystkich kroków.
 *
 * <ul>
 *   <li>{@code base} - cena bazowa formatu (2D 25.00, 3D 32.00, IMAX 40.00);</li>
 *   <li>{@code ticketType} - typ biletu w kodzie legacy: N normalny, S student, E senior, C dziecko;</li>
 *   <li>{@code program} - nazwa programu zniżek skonfigurowanego w kinie: STANDARD, STUDENT_WEEK
 *       ("tydzień studenta", wartość przykładowa tej sceny) albo PREMIERE; może być {@code null}.</li>
 * </ul>
 *
 * Testy wołają każdy wariant przez {@code PriceBoard.priceFor(PriceRequest)}, dlatego sygnatury wewnątrz
 * kroków mogą się zmieniać, a test równoważności dalej się kompiluje.
 */
public record PriceRequest(Money base, String ticketType, String program) {
}
