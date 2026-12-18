package pl.training.workshop.m5.s12_bridgemethods;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny s12: bilet normalny. Reguła cenowa dla niego to {@code StandardRule}.
 */
public record StandardTicket(Money basePrice) implements Ticket {
}
