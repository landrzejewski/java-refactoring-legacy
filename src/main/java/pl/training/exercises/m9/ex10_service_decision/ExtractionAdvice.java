package pl.training.exercises.m9.ex10_service_decision;

import java.util.Set;

/**
 * Kontrakt ćwiczenia: doradca decyzji o wydzieleniu usługi. Każdy wariant ma klasę
 * {@code ServiceExtractionAdvisor} z publicznym konstruktorem bez parametrów - nie zmieniaj go.
 */
public interface ExtractionAdvice {
    Verdict classify(Set<Driver> drivers);

    Set<ReadinessGap> readinessGaps(ModuleProfile profile);
}
