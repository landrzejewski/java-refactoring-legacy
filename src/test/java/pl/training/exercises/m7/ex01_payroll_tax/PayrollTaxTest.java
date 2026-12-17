package pl.training.exercises.m7.ex01_payroll_tax;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class PayrollTaxTest {

    @Nested
    class Start extends PayrollTaxContract {
        @Override
        protected PayrollService payroll() {
            return new pl.training.exercises.m7.ex01_payroll_tax.start.PayrollCalculator();
        }
    }

    @Nested
    class Solution extends PayrollTaxContract {
        @Override
        protected PayrollService payroll() {
            return new pl.training.exercises.m7.ex01_payroll_tax.solution.PayrollCalculator();
        }
    }
}
