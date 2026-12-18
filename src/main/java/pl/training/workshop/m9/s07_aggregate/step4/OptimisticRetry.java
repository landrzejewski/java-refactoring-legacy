package pl.training.workshop.m9.s07_aggregate.step4;

import pl.training.workshop.m9.s07_aggregate.ConcurrentModification;

/**
 * Ponowienie operacji po konflikcie wersji: za każdym razem od nowa wczytuje agregat (w {@code attempt}),
 * więc reguły są sprawdzane na aktualnych danych i mogą dać inną decyzję. Liczba prób jest ograniczona,
 * a w pętli wolno umieścić tylko pracę bez skutków zewnętrznych (slajd 9.7, „Współbieżność i blokada optymistyczna”).
 */
final class OptimisticRetry {
    static final int MAX_ATTEMPTS = 3;

    private OptimisticRetry() {
    }

    static void run(Runnable attempt) {
        for (int i = 1; ; i++) {
            try {
                attempt.run();
                return;
            } catch (ConcurrentModification conflict) {
                if (i == MAX_ATTEMPTS) {
                    throw conflict; // zgłoś konflikt wywołującemu zamiast ponawiać bez końca
                }
            }
        }
    }
}
