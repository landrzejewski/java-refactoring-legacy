package pl.training.workshop.m7.s06_parameter_object.step3;

import java.time.LocalDate;

/**
 * Krok 1: typ dla zlepka danych „data od - data do”, celowo BEZ sprawdzania poprawności.
 * Rekord jest obiektem wartości: niezmienny, porównywany po zawartości. Jego składowe ({@code from}, {@code to})
 * to publiczne API - kompilator generuje dla nich publiczne metody dostępu.
 */
public record Period(LocalDate from, LocalDate to) {
}
