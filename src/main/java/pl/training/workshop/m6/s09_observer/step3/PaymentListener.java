package pl.training.workshop.m6.s09_observer.step3;

/**
 * Krok 3: bez zmian - Obserwator (Observer) - jedyny typ odbiorcy, który zna serwis (podmiot, Subject).
 *
 * <p>Kontrakt: {@code onPaid} jest wołane synchronicznie, w wątku {@code confirm}, po
 * zapisaniu opłaty. Wyjątek z odbiorcy przerywa powiadamianie następnych (fail-fast).
 */
@FunctionalInterface
public interface PaymentListener {
    void onPaid(ReservationPaid event);
}
