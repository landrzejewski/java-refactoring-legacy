package pl.training.workshop.m1.s01_legacy_definition.step3;

import java.util.Objects;

/**
 * Rzetelny opis problemu ze slajdu 1.1: fakt, kontekst, konsekwencja i dowód, plus rodzaj ustalenia.
 *
 * <p>Konstruktor odrzuca opis bez którejkolwiek części. Najczęściej brakuje dowodu - a opis bez dowodu
 * to opinia („ten kod jest zły”), z którą nie da się dyskutować ani podjąć decyzji.
 */
public record Finding(FindingKind kind, String fact, String context, String consequence, String evidence) {

    public Finding {
        Objects.requireNonNull(kind, "rodzaj ustalenia jest wymagany");
        requireText(fact, "fakt: co dokładnie robi kod");
        requireText(context, "kontekst: jakie zmiany albo wymagania dotyczą tego miejsca");
        requireText(consequence, "konsekwencja: co się stanie, jeśli nic nie zrobimy");
        requireText(evidence, "dowód: test, zgłoszenie albo dane - bez dowodu to opinia, nie ustalenie");
    }

    private static void requireText(String value, String missing) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("brak części opisu - " + missing);
        }
    }
}
