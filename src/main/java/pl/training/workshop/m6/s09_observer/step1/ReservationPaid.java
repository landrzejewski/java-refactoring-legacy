package pl.training.workshop.m6.s09_observer.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: zdarzenie - fakt "rezerwacja opłacona" z danymi potrzebnymi odbiorcom.
 *
 * <p>Model wypychania (push): serwis przekazuje wszystkie dane w zdarzeniu, a odbiorca
 * niczego nie dopytuje. Rekord jest niemutowalny, więc żaden odbiorca nie zepsuje danych
 * następnemu.
 */
public record ReservationPaid(String reservationId, String email, String phone, Money amount) {
}
