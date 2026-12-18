package pl.training.workshop.m5.s13_sealed.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s13: bez zmian. Zamknięta hierarchia pozwala na {@code switch} bez {@code default}.
 */
public sealed interface Ticket permits StandardTicket, StudentTicket, SeniorTicket {
    Money basePrice();
}
