package pl.training.workshop.m8.s01_branchbyabstraction.step3;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (bez zmian od kroku 2): abstrakcja - kontrakt pod przyszłą implementację (Money, nie double).
 * Teraz stoją za nią dwie implementacje: {@link LegacyTicketPricing} i {@link ModernTicketPricing}.
 */
public interface TicketPricing {
    Money total(BookingRequest request);
}
