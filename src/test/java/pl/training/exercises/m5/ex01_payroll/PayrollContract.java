package pl.training.exercises.m5.ex01_payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Zachowanie działu płac. Te same testy uruchamia {@link PayrollTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu {@link PayrollService}.
 */
abstract class PayrollContract {

    private PayrollService payroll;

    protected abstract PayrollService payroll();

    @BeforeEach
    void setUp() {
        payroll = payroll();
    }

    @ParameterizedTest(name = "pensja {0}, godziny {1} -> {2}")
    @CsvSource({
            "8000.00, 159, 8000.00",
            "8000.00, 160, 8000.00",
            "8000.00, 161, 8075.00",
            "8000.00, 170, 8750.00",
            "8500.00, 161, 8579.69"})
    void fullTimeGetsSalaryPlusOvertimeAboveOneHundredSixtyHours(String salary, int hours, String expectedPay) {
        payroll.hireFullTime("E-01", "Anna Nowak", "IT", new BigDecimal(salary));
        payroll.logHours("E-01", hours);

        assertEquals("E-01 Anna Nowak (IT): " + expectedPay, payroll.payslip("E-01"));
    }

    @Test
    void fullTimeGetsSalaryEvenWithoutLoggedHours() {
        payroll.hireFullTime("E-01", "Anna Nowak", "IT", new BigDecimal("7200"));

        assertEquals("E-01 Anna Nowak (IT): 7200.00", payroll.payslip("E-01"));
    }

    @ParameterizedTest(name = "stawka {0}, godziny {1} -> {2}")
    @CsvSource({
            "95.50, 120, 11460.00",
            "95.50, 200, 19100.00",
            "120,     1, 120.00"})
    void contractorGetsHoursTimesRateWithoutOvertimeBonus(String rate, int hours, String expectedPay) {
        payroll.hireContractor("C-07", "Piotr Zielinski", "IT", new BigDecimal(rate));
        payroll.logHours("C-07", hours);

        assertEquals("C-07 Piotr Zielinski (IT): " + expectedPay, payroll.payslip("C-07"));
    }

    @Test
    void contractorWithoutHoursGetsNothing() {
        payroll.hireContractor("C-07", "Piotr Zielinski", "IT", new BigDecimal("95.50"));

        assertEquals("C-07 Piotr Zielinski (IT): 0.00", payroll.payslip("C-07"));
    }

    @Test
    void hoursAddUpAcrossEntries() {
        payroll.hireFullTime("E-01", "Anna Nowak", "IT", new BigDecimal("8000"));
        payroll.hireContractor("C-07", "Piotr Zielinski", "IT", new BigDecimal("100"));

        payroll.logHours("E-01", 100);
        payroll.logHours("E-01", 70);
        payroll.logHours("C-07", 30);
        payroll.logHours("C-07", 12);

        assertEquals("E-01 Anna Nowak (IT): 8750.00", payroll.payslip("E-01"));
        assertEquals("C-07 Piotr Zielinski (IT): 4200.00", payroll.payslip("C-07"));
    }

    @ParameterizedTest(name = "godziny {0} są odrzucane")
    @ValueSource(ints = {0, -8})
    void nonPositiveHoursAreRejectedForBothKinds(int hours) {
        payroll.hireFullTime("E-01", "Anna Nowak", "IT", new BigDecimal("8000"));
        payroll.hireContractor("C-07", "Piotr Zielinski", "IT", new BigDecimal("100"));

        assertThrows(IllegalArgumentException.class, () -> payroll.logHours("E-01", hours));
        assertThrows(IllegalArgumentException.class, () -> payroll.logHours("C-07", hours));
        assertEquals("E-01 Anna Nowak (IT): 8000.00", payroll.payslip("E-01"));
        assertEquals("C-07 Piotr Zielinski (IT): 0.00", payroll.payslip("C-07"));
    }

    @Test
    void departmentReportListsBothKindsSortedByIdWithTotal() {
        payroll.hireFullTime("E-02", "Ewa Lis", "IT", new BigDecimal("9000"));
        payroll.hireContractor("C-07", "Piotr Zielinski", "IT", new BigDecimal("95.50"));
        payroll.hireFullTime("E-01", "Anna Nowak", "IT", new BigDecimal("8000"));
        payroll.hireContractor("C-03", "Olga Wrona", "HR", new BigDecimal("80"));
        payroll.hireFullTime("E-05", "Jan Kot", "HR", new BigDecimal("6000"));
        payroll.logHours("C-07", 120);
        payroll.logHours("E-01", 170);
        payroll.logHours("C-03", 10);

        assertEquals("""
                Dzial IT
                C-07 Piotr Zielinski (IT): 11460.00
                E-01 Anna Nowak (IT): 8750.00
                E-02 Ewa Lis (IT): 9000.00
                Razem: 29210.00
                """, payroll.departmentReport("IT"));
        assertEquals("""
                Dzial HR
                C-03 Olga Wrona (HR): 800.00
                E-05 Jan Kot (HR): 6000.00
                Razem: 6800.00
                """, payroll.departmentReport("HR"));
    }

    @Test
    void departmentNameMustMatchExactly() {
        payroll.hireFullTime("E-01", "Anna Nowak", "IT", new BigDecimal("8000"));
        payroll.hireContractor("C-07", "Piotr Zielinski", "IT", new BigDecimal("100"));

        assertEquals("Dzial it\nRazem: 0.00\n", payroll.departmentReport("it"));
    }

    @Test
    void emptyDepartmentHasZeroTotal() {
        assertEquals("Dzial Logistyka\nRazem: 0.00\n", payroll.departmentReport("Logistyka"));
    }

    @Test
    void idMustBeUniqueAcrossBothKinds() {
        payroll.hireFullTime("X-01", "Anna Nowak", "IT", new BigDecimal("8000"));

        assertThrows(IllegalArgumentException.class,
                () -> payroll.hireContractor("X-01", "Piotr Zielinski", "IT", new BigDecimal("100")));
        assertThrows(IllegalArgumentException.class,
                () -> payroll.hireFullTime("X-01", "Ewa Lis", "HR", new BigDecimal("9000")));
        assertEquals("X-01 Anna Nowak (IT): 8000.00", payroll.payslip("X-01"));
    }

    @Test
    void unknownIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> payroll.logHours("E-99", 8));
        assertThrows(IllegalArgumentException.class, () -> payroll.payslip("E-99"));
    }
}
