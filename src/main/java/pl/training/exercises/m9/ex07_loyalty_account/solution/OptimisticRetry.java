package pl.training.exercises.m9.ex07_loyalty_account.solution;

import pl.training.exercises.m9.ex07_loyalty_account.ConcurrentModification;

/** Ponowienie po konflikcie wersji: każda próba wczytuje konto od nowa; najwyżej 3 próby. */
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
                    throw conflict;
                }
            }
        }
    }
}
