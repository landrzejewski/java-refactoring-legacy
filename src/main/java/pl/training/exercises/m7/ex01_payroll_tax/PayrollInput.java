package pl.training.exercises.m7.ex01_payroll_tax;

import java.math.BigDecimal;

/**
 * Wiersz z systemu kadrowego - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param baseSalary     pensja zasadnicza brutto za miesiąc
 * @param bonus          premia brutto za miesiąc (0, jeśli brak)
 * @param earnedThisYear suma wynagrodzeń brutto z wcześniejszych miesięcy tego roku
 * @param age            wiek pracownika w latach
 * @param student        czy pracownik ma status studenta
 * @param commuter       czy dojeżdża do pracy z innej miejscowości
 * @param jointFiling    czy rozlicza się wspólnie z małżonkiem
 * @param ppk            czy uczestniczy w Pracowniczych Planach Kapitałowych
 */
public record PayrollInput(BigDecimal baseSalary, BigDecimal bonus, BigDecimal earnedThisYear, int age,
                           boolean student, boolean commuter, boolean jointFiling, boolean ppk) {
}
