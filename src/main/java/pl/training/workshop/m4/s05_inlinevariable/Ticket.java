package pl.training.workshop.m4.s05_inlinevariable;

import java.time.Instant;

/**
 * Stabilny kontrakt sceny: wystawiony bilet, wspólny dla start i wszystkich kroków.
 *
 * @param code      kod biletu: kod seansu i kolejny numer, np. "D1-1"
 * @param label     tekst na bilecie z kodem, ceną i opłatą
 * @param issuedAt  chwila wystawienia (jeden odczyt zegara)
 * @param holdUntil do kiedy rezerwacja czeka na płatność (15 minut od wystawienia)
 */
public record Ticket(String code, String label, Instant issuedAt, Instant holdUntil) {
}
