package pl.training.exercises.m5.ex01_payroll.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FullTimeEmployee {

    private final String id;
    private final String name;
    private final String department;
    private final BigDecimal rate;
    private int hoursWorked;

    public FullTimeEmployee(String id, String name, String department, BigDecimal rate) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.rate = rate;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void logHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Liczba godzin musi byc dodatnia: " + hours);
        }
        hoursWorked += hours;
    }

    public boolean isInDepartment(String department) {
        return this.department.equals(department);
    }

    public BigDecimal pay() {
        int overtime = hoursWorked > 160 ? hoursWorked - 160 : 0;
        BigDecimal overtimePay = rate.multiply(new BigDecimal("1.5"))
                .multiply(BigDecimal.valueOf(overtime))
                .divide(BigDecimal.valueOf(160), 2, RoundingMode.HALF_UP);
        return rate.add(overtimePay).setScale(2, RoundingMode.HALF_UP);
    }

    public String payrollLine() {
        return id + " " + name + " (" + department + "): " + pay();
    }
}
