package pl.training.exercises.m6.ex15a_shipment_manifest.solution;

import java.util.ArrayList;
import java.util.List;

/**
 * Parametr zbierający problemów manifestu. Format wyniku ({@code "VALID"}, {@code "INVALID: "}, separator
 * {@code "; "}) jest tylko tutaj. Tworzony osobno dla każdego wywołania {@code validate} - to ono jest właścicielem.
 */
final class ManifestProblems {
    private final List<String> problems = new ArrayList<>();

    void add(String problem) {
        problems.add(problem);
    }

    String report() {
        return problems.isEmpty() ? "VALID" : "INVALID: " + String.join("; ", problems);
    }
}
