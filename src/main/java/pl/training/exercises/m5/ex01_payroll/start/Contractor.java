package pl.training.exercises.m5.ex01_payroll.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Contractor {

    private final String contractorId;
    private final String fullName;
    private final String department;
    private final BigDecimal rate;
    private int hours;

    public Contractor(String contractorId, String fullName, String department, BigDecimal rate) {
        this.contractorId = contractorId;
        this.fullName = fullName;
        this.department = department;
        this.rate = rate;
    }

    public String getContractorId() {
        return contractorId;
    }

    public String getFullName() {
        return fullName;
    }

    public void addHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Liczba godzin musi byc dodatnia: " + hours);
        }
        this.hours = this.hours + hours;
    }

    public boolean worksIn(String department) {
        return department.equals(this.department);
    }

    public BigDecimal pay() {
        return rate.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    public String payrollLine() {
        return String.format("%s %s (%s): %s", contractorId, fullName, department, pay());
    }
}
