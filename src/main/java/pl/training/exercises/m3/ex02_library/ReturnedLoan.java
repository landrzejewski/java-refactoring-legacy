package pl.training.exercises.m3.ex02_library;

import java.time.LocalDate;

/** Zwrot wypożyczenia - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy. */
public record ReturnedLoan(Loan loan, LocalDate returned) {
}
