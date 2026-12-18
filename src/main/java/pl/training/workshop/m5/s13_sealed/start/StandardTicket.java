package pl.training.workshop.m5.s13_sealed.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s13: bilet normalny (0% zniżki).
 */
public record StandardTicket(Money basePrice) implements Ticket {
}
