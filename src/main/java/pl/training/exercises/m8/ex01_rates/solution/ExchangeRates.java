package pl.training.exercises.m8.ex01_rates.solution;

/** Abstrakcja dostawcy kursów w języku usługi: daje aktualną tabelę, bez szczegółów formatu dostawcy. */
public interface ExchangeRates {

    RateTable current();
}
