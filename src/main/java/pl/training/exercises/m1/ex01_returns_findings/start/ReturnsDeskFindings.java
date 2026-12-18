package pl.training.exercises.m1.ex01_returns_findings.start;

import java.util.Map;

import pl.training.exercises.m1.ex01_returns_findings.Finding;
import pl.training.exercises.m1.ex01_returns_findings.Observation;

/**
 * Tu zapisujesz wynik diagnozy: dla każdej obserwacji O1-O5 jedno ustalenie z rodzajem.
 * Dopóki mapa jest pusta, testy klasyfikacji w kontrakcie są pomijane (skipped), a nie czerwone.
 */
public final class ReturnsDeskFindings {

    private ReturnsDeskFindings() {
    }

    public static Map<Observation, Finding> all() {
        return Map.of(); // TODO: pięć ustaleń - Observation.O1 ... O5
    }
}
