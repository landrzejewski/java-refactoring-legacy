package pl.training.exercises.m5.ex01_payroll.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FullTimeEmployee extends StaffMember {

    private static final int MONTHLY_HOURS = 160;
    private static final BigDecimal OVERTIME_FACTOR = new BigDecimal("1.5");

    private final BigDecimal monthlySalary;

    public FullTimeEmployee(String id, String name, String department, BigDecimal monthlySalary) {
        super(id, name, department);
        this.monthlySalary = monthlySalary;
    }

    @Override
    public BigDecimal pay() {
        int overtimeHours = Math.max(0, hoursWorked() - MONTHLY_HOURS);
        BigDecimal overtimePay = monthlySalary.multiply(OVERTIME_FACTOR)
                .multiply(BigDecimal.valueOf(overtimeHours))
                .divide(BigDecimal.valueOf(MONTHLY_HOURS), 2, RoundingMode.HALF_UP);
        return monthlySalary.add(overtimePay).setScale(2, RoundingMode.HALF_UP);
    }
}
