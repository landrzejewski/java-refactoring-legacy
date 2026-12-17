package pl.training.exercises.m5.ex01_payroll;

import java.math.BigDecimal;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Nieznany identyfikator, powtórzony identyfikator i niedodatnia liczba godzin kończą się {@link IllegalArgumentException}.
 */
public interface PayrollService {

    void hireFullTime(String id, String name, String department, BigDecimal monthlySalary);

    void hireContractor(String id, String name, String department, BigDecimal hourlyRate);

    void logHours(String id, int hours);

    String payslip(String id);

    String departmentReport(String department);
}
