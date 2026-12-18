package pl.training.workshop.m7.s06_parameter_object.step5;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Krok 5 - ZMIANA KONTRAKTU, nie refaktoryzacja: sprawdzanie poprawności w konstruktorze.
 * Wyjątek pojawia się teraz w chwili tworzenia okresu, także dla średniej dziennej, która wcześniej
 * odwróconych dat nie sprawdzała (zwracała 0.00). Osobny commit z testem opisującym nowy moment błędu.
 */
public record Period(LocalDate from, LocalDate to) {
    /** Krok 5: niepoprawnego okresu nie da się utworzyć („parse, don't validate”). */
    public Period {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from is after to");
        }
    }

    /** Liczba dni okresu, z obydwoma końcami: okres jednodniowy ma 1 dzień. */
    public long days() {
        return ChronoUnit.DAYS.between(from, to) + 1;
    }

    /** Czy dzień należy do okresu (obydwa końce włącznie). */
    public boolean contains(LocalDate day) {
        return !day.isBefore(from) && !day.isAfter(to);
    }
}
