package pl.training.workshop.m8.s01c_parallel_run;

/**
 * Wpis raportu weryfikacji w cieniu: dane wejściowe, oba plany i rodzaj zdarzenia. Przy błędzie nowej
 * implementacji {@code shadow} jest {@code null}, a {@code error} zawiera komunikat wyjątku.
 */
public record ShadowEvent(Kind kind, Cart input, QuotePlan authoritative, QuotePlan shadow, String error) {

    public enum Kind { MATCH, MISMATCH, FAILURE }
}
