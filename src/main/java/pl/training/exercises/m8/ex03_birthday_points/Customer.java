package pl.training.exercises.m8.ex03_birthday_points;

import java.time.LocalDate;

/** Klient programu lojalnościowego. {@code birthDate} bywa {@code null} - podanie daty urodzenia jest dobrowolne. */
public record Customer(String id, LocalDate birthDate, boolean regular) {
}
