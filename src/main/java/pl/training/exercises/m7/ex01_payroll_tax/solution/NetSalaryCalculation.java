package pl.training.exercises.m7.ex01_payroll_tax.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m7.ex01_payroll_tax.Payslip;

/** Obiekt metody: jedno obliczenie paska. Tworzony na każde wywołanie, dawne zmienne lokalne są polami. */
final class NetSalaryCalculation {

    private static final BigDecimal ANNUAL_CONTRIBUTION_CAP = new BigDecimal("250000.00");
    private static final BigDecimal PENSION_RATE = new BigDecimal("0.0976");
    private static final BigDecimal DISABILITY_RATE = new BigDecimal("0.015");
    private static final BigDecimal SICKNESS_RATE = new BigDecimal("0.0245");
    private static final BigDecimal HEALTH_RATE = new BigDecimal("0.09");
    private static final BigDecimal PPK_EMPLOYEE_RATE = new BigDecimal("0.02");
    private static final BigDecimal PPK_EMPLOYER_RATE = new BigDecimal("0.015");
    private static final BigDecimal YOUTH_RELIEF_LIMIT = new BigDecimal("85528");
    private static final BigDecimal LOWER_TAX_RATE = new BigDecimal("0.12");
    private static final BigDecimal HIGHER_TAX_RATE = new BigDecimal("0.32");
    private static final BigDecimal TAX_RELIEF = new BigDecimal("300");
    private static final BigDecimal NOTHING = BigDecimal.ZERO.setScale(2);

    private final MonthlyPay pay;
    private final Employee employee;
    private final List<String> notes = new ArrayList<>();

    private BigDecimal gross;
    private BigDecimal pension = NOTHING;
    private BigDecimal disability = NOTHING;
    private BigDecimal sickness = NOTHING;
    private BigDecimal health = NOTHING;
    private BigDecimal ppkEmployee = NOTHING;
    private BigDecimal ppkEmployer = NOTHING;
    private BigDecimal taxAdvance;

    NetSalaryCalculation(MonthlyPay pay, Employee employee) {
        this.pay = pay;
        this.employee = employee;
    }

    Payslip calculate() {
        gross = pay.gross();
        calculateContributions();
        calculatePpk();
        calculateTaxAdvance(taxBase());
        return new Payslip(gross, pension, disability, sickness, health, ppkEmployee, taxAdvance, net(),
                List.copyOf(notes));
    }

    private void calculateContributions() {
        if (employee.exemptFromContributions()) {
            notes.add("Student ponizej 26 lat: bez skladek ZUS i zdrowotnej");
            return;
        }
        BigDecimal cappedBase = cappedContributionBase();
        pension = money(cappedBase.multiply(PENSION_RATE));
        disability = money(cappedBase.multiply(DISABILITY_RATE));
        sickness = money(gross.multiply(SICKNESS_RATE));
        health = money(gross.subtract(socialContributions()).multiply(HEALTH_RATE));
    }

    private BigDecimal cappedContributionBase() {
        BigDecimal capLeft = ANNUAL_CONTRIBUTION_CAP.subtract(pay.earnedThisYear());
        if (capLeft.signum() > 0 && capLeft.compareTo(gross) >= 0) {
            return gross;
        }
        notes.add("Osiagniety roczny limit podstawy skladek emerytalnej i rentowej");
        return capLeft.max(BigDecimal.ZERO);
    }

    private void calculatePpk() {
        if (employee.ppk() == Ppk.NOT_ENROLLED) {
            return;
        }
        ppkEmployee = money(gross.multiply(PPK_EMPLOYEE_RATE));
        ppkEmployer = money(gross.multiply(PPK_EMPLOYER_RATE));
        notes.add("PPK: wplata pracownika " + ppkEmployee + ", pracodawcy " + ppkEmployer
                + " (wplata pracodawcy doliczona do przychodu)");
    }

    private BigDecimal taxBase() {
        if (employee.costs() == IncomeCosts.COMMUTER) {
            notes.add("Podwyzszone koszty uzyskania przychodu (dojazd)");
        }
        BigDecimal taxBase = gross.add(ppkEmployer)
                .subtract(socialContributions())
                .subtract(employee.costs().amount())
                .setScale(0, RoundingMode.HALF_UP);
        return taxBase.max(BigDecimal.ZERO);
    }

    private void calculateTaxAdvance(BigDecimal taxBase) {
        if (youthReliefApplies()) {
            taxAdvance = NOTHING;
            notes.add("Ulga dla mlodych: bez zaliczki podatku");
            return;
        }
        BigDecimal tax = progressiveTax(taxBase).subtract(TAX_RELIEF).max(BigDecimal.ZERO);
        taxAdvance = tax.setScale(0, RoundingMode.HALF_UP).setScale(2);
    }

    private boolean youthReliefApplies() {
        return employee.young() && pay.earnedIncludingThisMonth().compareTo(YOUTH_RELIEF_LIMIT) <= 0;
    }

    private BigDecimal progressiveTax(BigDecimal taxBase) {
        if (employee.filing() == Filing.JOINT) {
            notes.add("Rozliczenie wspolne z malzonkiem: prog 20000");
        }
        BigDecimal threshold = employee.filing().taxThreshold();
        if (taxBase.compareTo(threshold) <= 0) {
            return taxBase.multiply(LOWER_TAX_RATE);
        }
        notes.add("Przekroczony prog podatkowy: nadwyzka wg stawki 32%");
        return threshold.multiply(LOWER_TAX_RATE).add(taxBase.subtract(threshold).multiply(HIGHER_TAX_RATE));
    }

    private BigDecimal socialContributions() {
        return pension.add(disability).add(sickness);
    }

    private BigDecimal net() {
        return gross.subtract(socialContributions()).subtract(health).subtract(ppkEmployee).subtract(taxAdvance);
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
