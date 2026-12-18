package pl.training.workshop.m6.s09_observer.step3;

import pl.training.workshop.shared.Money;

/** Krok 3: bez zmian - zdarzenie "rezerwacja opłacona" z danymi potrzebnymi odbiorcom (model wypychania). */
public record ReservationPaid(String reservationId, String email, String phone, Money amount) {
}
