package pl.training.workshop.m8.s01_branchbyabstraction.step4;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;
import pl.training.workshop.shared.Money;

/**
 * Krok 4 (bez zmian od kroku 2): abstrakcja zostaje jako szew dla testów i kolejnych zmian,
 * choć ma już tylko jedną implementację. Stara implementacja i przełącznik zostały usunięte.
 */
public interface TicketPricing {
    Money total(BookingRequest request);
}
