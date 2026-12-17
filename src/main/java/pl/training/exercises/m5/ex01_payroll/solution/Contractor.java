package pl.training.exercises.m5.ex01_payroll.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Contractor extends StaffMember {

    private final BigDecimal hourlyRate;

    public Contractor(String id, String name, String department, BigDecimal hourlyRate) {
        super(id, name, department);
        this.hourlyRate = hourlyRate;
    }

    @Override
    public BigDecimal pay() {
        return hourlyRate.multiply(BigDecimal.valueOf(hoursWorked())).setScale(2, RoundingMode.HALF_UP);
    }
}
