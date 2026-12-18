package pl.training.workshop.m6.s09_observer.step3;

import pl.training.workshop.m6.s09_observer.LoyaltyProgram;

/**
 * Krok 3: bez zmian - obserwator konkretny - punkty lojalnościowe, 1 punkt za każde pełne 10.00.
 *
 * <p>Przejął jedną linię z dawnego {@code notifyPaid}. {@code intValue()} obcina część
 * ułamkową, więc 95.50 daje 9 punktów, tak jak w start.
 */
public record LoyaltyPoints(LoyaltyProgram loyalty) implements PaymentListener {
    @Override
    public void onPaid(ReservationPaid event) {
        loyalty.addPoints(event.email(), event.amount().amount().intValue() / 10);
    }
}
