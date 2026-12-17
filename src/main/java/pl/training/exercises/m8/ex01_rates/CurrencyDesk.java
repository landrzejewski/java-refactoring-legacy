package pl.training.exercises.m8.ex01_rates;

import java.math.BigDecimal;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface CurrencyDesk {

    /** Przelicza kwotę z waluty {@code from} na {@code to}; wynik z dokładnością do grosza. */
    BigDecimal convert(BigDecimal amount, String from, String to);

    /** Kurs krzyżowy jako tekst, np. {@code 1 EUR = 4.2950 PLN}. */
    String quote(String from, String to);

    /** Tabela kursów średnich do wywieszenia w kantorze. */
    String board();
}
