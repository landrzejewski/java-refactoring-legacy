package pl.training.exercises.m8.ex01_rates.solution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Tabela kursów średnich: ile złotych kosztuje jedna jednostka waluty. Waluty są uporządkowane po kodzie. */
public record RateTable(LocalDate date, Map<String, BigDecimal> plnPerUnit) {

    public static final String PLN = "PLN";

    public RateTable {
        plnPerUnit = Collections.unmodifiableSortedMap(new TreeMap<>(plnPerUnit));
    }

    public BigDecimal plnPer(String currency) {
        if (PLN.equals(currency)) {
            return BigDecimal.ONE;
        }
        BigDecimal rate = plnPerUnit.get(currency);
        if (rate == null) {
            throw new IllegalArgumentException("Nieznana waluta: " + currency);
        }
        return rate;
    }
}
