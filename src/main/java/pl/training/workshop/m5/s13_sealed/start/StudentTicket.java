package pl.training.workshop.m5.s13_sealed.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s13: bilet studencki (25% zniżki).
 */
public record StudentTicket(Money basePrice) implements Ticket {
}
