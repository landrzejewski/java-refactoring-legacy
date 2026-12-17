package pl.training.exercises.m7.ex01_payroll_tax;

import java.math.BigDecimal;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface PayrollService {

    /** Pasek dla pracownika etatowego. */
    Payslip payslip(PayrollInput employee);

    /** Pasek dla stażysty: stypendium bez premii, stażysta jest studentem, bez PPK i bez szczególnych ustawień. */
    Payslip internPayslip(BigDecimal stipend, int age);
}
