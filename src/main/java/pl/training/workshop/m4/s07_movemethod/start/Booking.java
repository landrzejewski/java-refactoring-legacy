package pl.training.workshop.m4.s07_movemethod.start;

/**
 * Rezerwacja jednego miejsca na seans. W scenie bez zmian: to tylko dane, które BookingPrinter
 * składa w wydruk.
 *
 * @param seat numer miejsca; {@code Integer}, bo tak przychodzi ze starego API
 */
public record Booking(String id, Screening screening, Integer seat) {
}
