package pl.training.workshop.m7.s03_breakresponsibilities;

import java.util.List;

/**
 * Stabilny kontrakt sceny: prośba o rezerwację, ta sama dla start i każdego kroku.
 *
 * @param email  adres klienta; musi zawierać znak @
 * @param format 2D, 3D albo IMAX (inny format liczy się jak 2D)
 * @param seats  miejsca w postaci litera A-L + numer, np. C10; numer 10 i wyżej to miejsce VIP
 */
public record BookingRequest(String email, String format, List<String> seats) {
}
