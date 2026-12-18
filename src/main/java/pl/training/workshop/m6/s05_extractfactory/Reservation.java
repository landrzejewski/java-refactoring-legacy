package pl.training.workshop.m6.s05_extractfactory;

import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny s05: utworzona rezerwacja - numer, kanał, e-mail, miejsca, opłata i termin ważności.
 *
 * <p>Kanał ONLINE ma opłatę 2.00 za miejsce i 15 minut na zapłatę ({@code expiresAt}). Kasa (BOX_OFFICE)
 * płaci od razu, więc opłata wynosi 0.00, a {@code expiresAt == null}. Rekord jest wspólny dla start i kroków,
 * dzięki czemu test porównuje te same dane w każdym wariancie.
 */
public record Reservation(String id, String channel, String email, List<String> seats,
                          Money fee, LocalDateTime expiresAt) {
}
