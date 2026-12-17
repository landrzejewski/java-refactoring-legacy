package pl.training.exercises.m7.ex01_payroll_tax.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m7.ex01_payroll_tax.PayrollInput;
import pl.training.exercises.m7.ex01_payroll_tax.PayrollService;
import pl.training.exercises.m7.ex01_payroll_tax.Payslip;

public class PayrollCalculator implements PayrollService {

    @Override
    public Payslip payslip(PayrollInput employee) {
        return calculate(employee.baseSalary(), employee.bonus(), employee.earnedThisYear(), employee.age(),
                employee.student(), employee.commuter(), employee.jointFiling(), employee.ppk());
    }

    @Override
    public Payslip internPayslip(BigDecimal stipend, int age) {
        return calculate(stipend, BigDecimal.ZERO, BigDecimal.ZERO, age, true, false, false, false);
    }

    public Payslip calculate(BigDecimal baseSalary, BigDecimal bonus, BigDecimal earnedThisYear, int age,
                             boolean student, boolean commuter, boolean jointFiling, boolean ppk) {
        List<String> notes = new ArrayList<>();
        BigDecimal gross = baseSalary.add(bonus).setScale(2, RoundingMode.HALF_UP);

        BigDecimal pension = BigDecimal.ZERO.setScale(2);
        BigDecimal disability = BigDecimal.ZERO.setScale(2);
        BigDecimal sickness = BigDecimal.ZERO.setScale(2);
        BigDecimal health = BigDecimal.ZERO.setScale(2);
        if (student && age < 26) {
            notes.add("Student ponizej 26 lat: bez skladek ZUS i zdrowotnej");
        } else {
            BigDecimal limitBase = gross;
            BigDecimal left = new BigDecimal("250000.00").subtract(earnedThisYear);
            if (left.signum() <= 0) {
                limitBase = BigDecimal.ZERO;
                notes.add("Osiagniety roczny limit podstawy skladek emerytalnej i rentowej");
            } else if (left.compareTo(gross) < 0) {
                limitBase = left;
                notes.add("Osiagniety roczny limit podstawy skladek emerytalnej i rentowej");
            }
            pension = limitBase.multiply(new BigDecimal("0.0976")).setScale(2, RoundingMode.HALF_UP);
            disability = limitBase.multiply(new BigDecimal("0.015")).setScale(2, RoundingMode.HALF_UP);
            sickness = gross.multiply(new BigDecimal("0.0245")).setScale(2, RoundingMode.HALF_UP);
            BigDecimal afterSocial = gross.subtract(pension).subtract(disability).subtract(sickness);
            health = afterSocial.multiply(new BigDecimal("0.09")).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal ppkEmployee = BigDecimal.ZERO.setScale(2);
        BigDecimal ppkEmployer = BigDecimal.ZERO.setScale(2);
        if (ppk) {
            ppkEmployee = gross.multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP);
            ppkEmployer = gross.multiply(new BigDecimal("0.015")).setScale(2, RoundingMode.HALF_UP);
            notes.add("PPK: wplata pracownika " + ppkEmployee + ", pracodawcy " + ppkEmployer
                    + " (wplata pracodawcy doliczona do przychodu)");
        }

        BigDecimal costs;
        if (commuter) {
            costs = new BigDecimal("300.00");
            notes.add("Podwyzszone koszty uzyskania przychodu (dojazd)");
        } else {
            costs = new BigDecimal("250.00");
        }
        BigDecimal taxBase = gross.add(ppkEmployer)
                .subtract(pension).subtract(disability).subtract(sickness)
                .subtract(costs)
                .setScale(0, RoundingMode.HALF_UP);
        if (taxBase.signum() < 0) {
            taxBase = BigDecimal.ZERO;
        }

        BigDecimal taxAdvance;
        if (age < 26 && earnedThisYear.add(gross).compareTo(new BigDecimal("85528")) <= 0) {
            taxAdvance = BigDecimal.ZERO.setScale(2);
            notes.add("Ulga dla mlodych: bez zaliczki podatku");
        } else {
            BigDecimal threshold = new BigDecimal("10000");
            if (jointFiling) {
                threshold = new BigDecimal("20000");
                notes.add("Rozliczenie wspolne z malzonkiem: prog 20000");
            }
            BigDecimal tax;
            if (taxBase.compareTo(threshold) > 0) {
                tax = threshold.multiply(new BigDecimal("0.12"))
                        .add(taxBase.subtract(threshold).multiply(new BigDecimal("0.32")));
                notes.add("Przekroczony prog podatkowy: nadwyzka wg stawki 32%");
            } else {
                tax = taxBase.multiply(new BigDecimal("0.12"));
            }
            tax = tax.subtract(new BigDecimal("300"));
            if (tax.signum() < 0) {
                tax = BigDecimal.ZERO;
            }
            taxAdvance = tax.setScale(0, RoundingMode.HALF_UP).setScale(2);
        }

        BigDecimal net = gross
                .subtract(pension).subtract(disability).subtract(sickness)
                .subtract(health)
                .subtract(ppkEmployee)
                .subtract(taxAdvance);
        return new Payslip(gross, pension, disability, sickness, health, ppkEmployee, taxAdvance, net,
                List.copyOf(notes));
    }
}
