package pl.training.workshop.m7.s06_parameter_object.step4;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Krok 4: do typu trafiły operacje, które dotyczą wyłącznie jego danych: {@code days()} i {@code contains(day)}.
 * Sprawdzania poprawności nadal NIE ma - to osobny krok 5.
 */
public record Period(LocalDate from, LocalDate to) {
    /** Liczba dni okresu, z obydwoma końcami: okres jednodniowy ma 1 dzień. */
    public long days() {
        return ChronoUnit.DAYS.between(from, to) + 1;
    }

    /** Czy dzień należy do okresu (obydwa końce włącznie). */
    public boolean contains(LocalDate day) {
        return !day.isBefore(from) && !day.isAfter(to);
    }
}
