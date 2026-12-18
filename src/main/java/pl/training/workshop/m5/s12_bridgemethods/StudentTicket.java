package pl.training.workshop.m5.s12_bridgemethods;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny s12: bilet studencki z numerem legitymacji. Reguła to {@code StudentRule} (25%).
 */
public record StudentTicket(Money basePrice, String studentId) implements Ticket {
}
