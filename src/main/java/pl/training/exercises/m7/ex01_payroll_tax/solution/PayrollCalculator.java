package pl.training.exercises.m7.ex01_payroll_tax.solution;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex01_payroll_tax.PayrollInput;
import pl.training.exercises.m7.ex01_payroll_tax.PayrollService;
import pl.training.exercises.m7.ex01_payroll_tax.Payslip;

public class PayrollCalculator implements PayrollService {

    @Override
    public Payslip payslip(PayrollInput employee) {
        return calculate(MonthlyPay.of(employee), Employee.of(employee));
    }

    @Override
    public Payslip internPayslip(BigDecimal stipend, int age) {
        return calculate(MonthlyPay.stipend(stipend), Employee.intern(age));
    }

    public Payslip calculate(MonthlyPay pay, Employee employee) {
        return new NetSalaryCalculation(pay, employee).calculate();
    }
}
