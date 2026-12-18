package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Ręcznie napisany odpowiednik „strict mocks” (bez Mockito): lista oczekiwanych wywołań w ustalonej
 * kolejności. Każde wywołanie spoza listy albo w innej kolejności kończy test od razu.
 */
final class StrictExpectations {
    private final Deque<String> expected;

    StrictExpectations(String... calls) {
        this.expected = new ArrayDeque<>(List.of(calls));
    }

    void called(String call) {
        assertTrue(!expected.isEmpty(), "nieoczekiwane wywołanie: " + call);
        assertEquals(expected.removeFirst(), call, "wywołanie niezgodne z oczekiwaną kolejnością");
    }

    void verifyAllCalled() {
        assertEquals(List.of(), List.copyOf(expected), "brakujące wywołania");
    }
}
