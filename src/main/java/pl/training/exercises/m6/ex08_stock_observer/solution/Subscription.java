package pl.training.exercises.m6.ex08_stock_observer.solution;

/**
 * Uchwyt rejestracji. {@link #cancel()} usuwa dokładnie tę jedną rejestrację, także gdy ten sam obserwator
 * jest zarejestrowany kilka razy (slajd „Kolejność, błędy i czas życia obserwatorów”, lapsed listener).
 */
public interface Subscription {
    void cancel();
}
