package pl.training.exercises.m7.ex01_payroll_tax;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie kalkulatora wynagrodzeń. Te same testy uruchamia {@link PayrollTaxTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link PayrollService}, {@link PayrollInput} i {@link Payslip}.
 */
abstract class PayrollTaxContract {

    private static final String CAP_NOTE = "Osiagniety roczny limit podstawy skladek emerytalnej i rentowej";
    private static final String STUDENT_NOTE = "Student ponizej 26 lat: bez skladek ZUS i zdrowotnej";
    private static final String YOUTH_NOTE = "Ulga dla mlodych: bez zaliczki podatku";
    private static final String COMMUTER_NOTE = "Podwyzszone koszty uzyskania przychodu (dojazd)";
    private static final String JOINT_NOTE = "Rozliczenie wspolne z malzonkiem: prog 20000";
    private static final String THRESHOLD_NOTE = "Przekroczony prog podatkowy: nadwyzka wg stawki 32%";

    protected abstract PayrollService payroll();

    /** Pracownik 35 lat, bez premii, pierwszy miesiąc roku, bez żadnych ustawień szczególnych. */
    private static Input regular(String baseSalary) {
        return new Input(baseSalary, "0.00", "0.00", 35, false, false, false, false);
    }

    private Payslip pay(Input input) {
        return payroll().payslip(input.toPayrollInput());
    }

    @Test
    void wholePayslipForRegularEmployee() {
        Payslip payslip = pay(regular("8000.00"));

        assertPayslip(payslip, "8000.00", "780.80", "120.00", "196.00", "621.29", "0.00", "498.00", "5783.91");
        assertEquals(List.of(), payslip.notes());
    }

    @Test
    void bonusIsPartOfGross() {
        Payslip payslip = pay(regular("6000.00").withBonus("2000.00"));

        assertPayslip(payslip, "8000.00", "780.80", "120.00", "196.00", "621.29", "0.00", "498.00", "5783.91");
    }

    @Test
    void taxBaseIsRoundedHalfUpToWholeZloty() {
        // podstawa 4070.54 -> 4071; podatek 4071 * 12% - 300 = 188.52 -> 189
        Payslip payslip = pay(regular("5007.00"));

        assertPayslip(payslip, "5007.00", "488.68", "75.11", "122.67", "388.85", "0.00", "189.00", "3742.69");
    }

    @Test
    void taxReliefNeverMakesTaxNegative() {
        Payslip payslip = pay(regular("2000.00"));

        assertMoney("0.00", payslip.taxAdvance());
        assertMoney("1570.48", payslip.net());
    }

    @Test
    void commuterHasHigherIncomeCosts() {
        Payslip payslip = pay(regular("8000.00").commuting());

        assertMoney("492.00", payslip.taxAdvance());
        assertMoney("5789.91", payslip.net());
        assertEquals(List.of(COMMUTER_NOTE), payslip.notes());
    }

    @Test
    void higherRateOnlyForTaxBaseAboveThreshold() {
        Payslip atThreshold = pay(regular("11879.00"));      // podstawa 10000
        Payslip aboveThreshold = pay(regular("11880.00"));   // podstawa 10001

        assertMoney("900.00", atThreshold.taxAdvance());
        assertEquals(List.of(), atThreshold.notes());
        assertMoney("900.00", aboveThreshold.taxAdvance());
        assertEquals(List.of(THRESHOLD_NOTE), aboveThreshold.notes());
    }

    @Test
    void highSalaryPaysHigherRateOnSurplus() {
        Payslip payslip = pay(regular("20000.00"));

        assertPayslip(payslip, "20000.00", "1952.00", "300.00", "490.00", "1553.22", "0.00", "3143.00", "12561.78");
        assertEquals(List.of(THRESHOLD_NOTE), payslip.notes());
    }

    @Test
    void jointFilingDoublesThreshold() {
        Payslip payslip = pay(regular("20000.00").filingJointly());

        assertMoney("1741.00", payslip.taxAdvance());
        assertMoney("13963.78", payslip.net());
        assertEquals(List.of(JOINT_NOTE), payslip.notes());
    }

    @Test
    void jointFilingAboveDoubledThreshold() {
        Payslip payslip = pay(regular("30000.00").filingJointly());

        assertEquals(List.of(JOINT_NOTE, THRESHOLD_NOTE), payslip.notes());
    }

    @Test
    void youthReliefBelowTwentySix() {
        Payslip payslip = pay(regular("8000.00").aged(25));

        assertPayslip(payslip, "8000.00", "780.80", "120.00", "196.00", "621.29", "0.00", "0.00", "6281.91");
        assertEquals(List.of(YOUTH_NOTE), payslip.notes());
    }

    @Test
    void noYouthReliefFromTwentySix() {
        Payslip payslip = pay(regular("8000.00").aged(26));

        assertMoney("498.00", payslip.taxAdvance());
        assertEquals(List.of(), payslip.notes());
    }

    @ParameterizedTest(name = "zarobione wcześniej {0} -> zaliczka {1}")
    @CsvSource({
            "77528.00, 0.00",
            "77528.01, 498.00"})
    void youthReliefUpToAnnualLimitInclusive(String earnedThisYear, String taxAdvance) {
        Payslip payslip = pay(regular("8000.00").aged(25).earnedBefore(earnedThisYear));

        assertMoney(taxAdvance, payslip.taxAdvance());
    }

    @Test
    void studentBelowTwentySixPaysNoContributions() {
        Payslip payslip = pay(regular("4000.00").aged(22).asStudent());

        assertPayslip(payslip, "4000.00", "0.00", "0.00", "0.00", "0.00", "0.00", "0.00", "4000.00");
        assertEquals(List.of(STUDENT_NOTE, YOUTH_NOTE), payslip.notes());
    }

    @Test
    void studentWithoutYouthReliefStillPaysNoContributions() {
        Payslip payslip = pay(regular("4000.00").aged(22).asStudent().earnedBefore("90000.00"));

        assertPayslip(payslip, "4000.00", "0.00", "0.00", "0.00", "0.00", "0.00", "150.00", "3850.00");
        assertEquals(List.of(STUDENT_NOTE), payslip.notes());
    }

    @Test
    void studentFromTwentySixPaysEverything() {
        Payslip payslip = pay(regular("4000.00").aged(26).asStudent());

        assertPayslip(payslip, "4000.00", "390.40", "60.00", "98.00", "310.64", "0.00", "84.00", "3056.96");
        assertEquals(List.of(), payslip.notes());
    }

    @Test
    void contributionCapReachedExactlyThisMonthKeepsFullContributions() {
        Payslip payslip = pay(regular("8000.00").earnedBefore("242000.00"));

        assertMoney("780.80", payslip.pension());
        assertMoney("120.00", payslip.disability());
        assertEquals(List.of(), payslip.notes());
    }

    @Test
    void contributionCapCrossedThisMonthLimitsPensionAndDisability() {
        Payslip payslip = pay(regular("8000.00").earnedBefore("246000.00"));

        assertPayslip(payslip, "8000.00", "390.40", "60.00", "196.00", "661.82", "0.00", "552.00", "6139.78");
        assertEquals(List.of(CAP_NOTE), payslip.notes());
    }

    @ParameterizedTest(name = "zarobione wcześniej {0}")
    @CsvSource({"250000.00", "300000.00"})
    void contributionCapAlreadyReachedLeavesOnlySickness(String earnedThisYear) {
        Payslip payslip = pay(regular("8000.00").earnedBefore(earnedThisYear));

        assertPayslip(payslip, "8000.00", "0.00", "0.00", "196.00", "702.36", "0.00", "606.00", "6495.64");
        assertEquals(List.of(CAP_NOTE), payslip.notes());
    }

    @Test
    void ppkDeductsEmployeeShareAndTaxesEmployerShare() {
        Payslip payslip = pay(regular("8000.00").inPpk());

        assertPayslip(payslip, "8000.00", "780.80", "120.00", "196.00", "621.29", "160.00", "513.00", "5608.91");
        assertEquals(List.of("PPK: wplata pracownika 160.00, pracodawcy 120.00 (wplata pracodawcy doliczona do przychodu)"),
                payslip.notes());
    }

    @Test
    void notesKeepTheirOrder() {
        Payslip payslip = pay(regular("9000.00").withBonus("3000.00").earnedBefore("248000.00").aged(40).commuting().inPpk());

        assertEquals(List.of(
                CAP_NOTE,
                "PPK: wplata pracownika 240.00, pracodawcy 180.00 (wplata pracodawcy doliczona do przychodu)",
                COMMUTER_NOTE,
                THRESHOLD_NOTE), payslip.notes());
    }

    @Test
    void youngInternGetsWholeStipend() {
        Payslip payslip = payroll().internPayslip(new BigDecimal("3000.00"), 24);

        assertPayslip(payslip, "3000.00", "0.00", "0.00", "0.00", "0.00", "0.00", "0.00", "3000.00");
        assertEquals(List.of(STUDENT_NOTE, YOUTH_NOTE), payslip.notes());
    }

    @Test
    void olderInternIsTaxedLikeRegularEmployee() {
        Payslip payslip = payroll().internPayslip(new BigDecimal("4000.00"), 30);

        assertPayslip(payslip, "4000.00", "390.40", "60.00", "98.00", "310.64", "0.00", "84.00", "3056.96");
        assertEquals(List.of(), payslip.notes());
    }

    private static void assertPayslip(Payslip payslip, String gross, String pension, String disability, String sickness,
                                      String health, String ppk, String taxAdvance, String net) {
        assertEquals(
                List.of(gross, pension, disability, sickness, health, ppk, taxAdvance, net),
                List.of(payslip.gross(), payslip.pension(), payslip.disability(), payslip.sickness(),
                                payslip.health(), payslip.ppk(), payslip.taxAdvance(), payslip.net()).stream()
                        .map(BigDecimal::toPlainString).toList(),
                "brutto, emerytalna, rentowa, chorobowa, zdrowotna, PPK, zaliczka, netto");
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(expected, actual.toPlainString());
    }

    /** Budowniczy danych wejściowych tylko na potrzeby testów. */
    private record Input(String baseSalary, String bonus, String earnedThisYear, int age,
                         boolean student, boolean commuter, boolean jointFiling, boolean ppk) {

        Input withBonus(String value) {
            return new Input(baseSalary, value, earnedThisYear, age, student, commuter, jointFiling, ppk);
        }

        Input earnedBefore(String value) {
            return new Input(baseSalary, bonus, value, age, student, commuter, jointFiling, ppk);
        }

        Input aged(int value) {
            return new Input(baseSalary, bonus, earnedThisYear, value, student, commuter, jointFiling, ppk);
        }

        Input asStudent() {
            return new Input(baseSalary, bonus, earnedThisYear, age, true, commuter, jointFiling, ppk);
        }

        Input commuting() {
            return new Input(baseSalary, bonus, earnedThisYear, age, student, true, jointFiling, ppk);
        }

        Input filingJointly() {
            return new Input(baseSalary, bonus, earnedThisYear, age, student, commuter, true, ppk);
        }

        Input inPpk() {
            return new Input(baseSalary, bonus, earnedThisYear, age, student, commuter, jointFiling, true);
        }

        PayrollInput toPayrollInput() {
            return new PayrollInput(new BigDecimal(baseSalary), new BigDecimal(bonus), new BigDecimal(earnedThisYear),
                    age, student, commuter, jointFiling, ppk);
        }
    }
}
