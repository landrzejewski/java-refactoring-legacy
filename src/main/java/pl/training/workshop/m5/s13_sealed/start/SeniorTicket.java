package pl.training.workshop.m5.s13_sealed.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s13: bilet seniora (30% zniżki).
 */
public record SeniorTicket(Money basePrice) implements Ticket {
}
