package pl.training.workshop.m5.s13_sealed.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s13: bez zmian. Bilet normalny (0%).
 */
public record StandardTicket(Money basePrice) implements Ticket {
}
