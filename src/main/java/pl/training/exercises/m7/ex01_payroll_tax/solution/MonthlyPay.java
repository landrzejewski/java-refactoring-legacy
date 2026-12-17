package pl.training.exercises.m7.ex01_payroll_tax.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m7.ex01_payroll_tax.PayrollInput;

/** Wynagrodzenie za miesiąc razem z tym, co pracownik zarobił wcześniej w tym roku. */
public record MonthlyPay(BigDecimal baseSalary, BigDecimal bonus, BigDecimal earnedThisYear) {

    static MonthlyPay of(PayrollInput input) {
        return new MonthlyPay(input.baseSalary(), input.bonus(), input.earnedThisYear());
    }

    static MonthlyPay stipend(BigDecimal stipend) {
        return new MonthlyPay(stipend, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    BigDecimal gross() {
        return baseSalary.add(bonus).setScale(2, RoundingMode.HALF_UP);
    }

    BigDecimal earnedIncludingThisMonth() {
        return earnedThisYear.add(gross());
    }
}
