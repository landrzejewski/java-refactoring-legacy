package pl.training.workshop.m6.s09_observer.step2;

/**
 * Krok 2: Obserwator (Observer) - jedyny typ odbiorcy, który zna serwis (podmiot, Subject).
 *
 * <p>Kontrakt: {@code onPaid} jest wołane synchronicznie, w wątku {@code confirm}, po
 * zapisaniu opłaty. Wyjątek z odbiorcy przerywa powiadamianie następnych (fail-fast).
 */
@FunctionalInterface
public interface PaymentListener {
    void onPaid(ReservationPaid event);
}
