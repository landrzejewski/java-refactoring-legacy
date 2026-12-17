package pl.training.exercises.m7.ex02_insurance_claim.solution;

/** Kontrole kontraktu. Działają zawsze, w odróżnieniu od {@code assert}, który w Javie jest domyślnie wyłączony. */
final class Contracts {

    private Contracts() {
    }

    /** Warunek wstępny: obowiązek klienta. */
    static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /** Warunek końcowy: obietnica operacji. */
    static void ensure(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
