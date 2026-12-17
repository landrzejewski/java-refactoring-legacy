package pl.training.exercises.m5.ex01_payroll;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class PayrollTest {

    @Nested
    class Start extends PayrollContract {
        @Override
        protected PayrollService payroll() {
            return new pl.training.exercises.m5.ex01_payroll.start.PayrollOffice();
        }
    }

    @Nested
    class Solution extends PayrollContract {
        @Override
        protected PayrollService payroll() {
            return new pl.training.exercises.m5.ex01_payroll.solution.PayrollOffice();
        }
    }
}
