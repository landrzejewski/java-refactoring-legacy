package pl.training.workshop.m6.s09_observer.step3;

/**
 * Krok 3: uchwyt subskrypcji - {@code close()} wyrejestrowuje dokładnie jedną rejestrację.
 *
 * <p>Idempotentny: drugie {@code close()} nic nie robi. Rozszerza {@code AutoCloseable}, więc
 * działa w try-with-resources, a nadpisane {@code close()} nie deklaruje wyjątków. Niezamknięta
 * subskrypcja trzyma odbiorcę w pamięci tak długo jak serwis (problem zapomnianego słuchacza).
 */
@FunctionalInterface
public interface Subscription extends AutoCloseable {
    @Override
    void close();
}
