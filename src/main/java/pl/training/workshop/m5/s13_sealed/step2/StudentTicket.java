package pl.training.workshop.m5.s13_sealed.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s13: bez zmian. Bilet studencki (25%).
 */
public record StudentTicket(Money basePrice) implements Ticket {
}
