package pl.training.exercises.m1.ex01_returns_findings;

import java.util.Objects;

/** Rzetelny opis problemu (slajd 1.1): rodzaj, fakt, kontekst, konsekwencja i dowód. Każda część jest wymagana. */
public record Finding(FindingKind kind, String fact, String context, String consequence, String evidence) {

    public Finding {
        Objects.requireNonNull(kind, "rodzaj ustalenia jest wymagany");
        requireText(fact, "fakt");
        requireText(context, "kontekst");
        requireText(consequence, "konsekwencja");
        requireText(evidence, "dowód - bez dowodu to opinia, nie ustalenie");
    }

    private static void requireText(String value, String missing) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("brak części opisu: " + missing);
        }
    }
}
