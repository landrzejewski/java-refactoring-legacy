package pl.training.workshop.m8.s01c_parallel_run;

import java.util.List;

/** Plan działań: odpowiedź dla klienta i lista skutków do wykonania. Wynik czystego obliczenia. */
public record QuotePlan(QuoteResponse response, List<Effect> effects) {
}
