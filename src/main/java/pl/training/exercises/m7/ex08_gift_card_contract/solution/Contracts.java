package pl.training.exercises.m7.ex08_gift_card_contract.solution;

/** {@code require}: warunek wstępny (winny klient), {@code ensure}: warunek końcowy i niezmiennik (winna klasa). */
final class Contracts {
    private Contracts() {
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    static void ensure(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
