package pl.training.exercises.m5.ex01_payroll.solution;

import java.math.BigDecimal;

public abstract class StaffMember {

    private final String id;
    private final String name;
    private final String department;
    private int hoursWorked;

    protected StaffMember(String id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public final String getId() {
        return id;
    }

    protected final int hoursWorked() {
        return hoursWorked;
    }

    public final void logHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Liczba godzin musi byc dodatnia: " + hours);
        }
        hoursWorked += hours;
    }

    public final boolean worksIn(String department) {
        return this.department.equals(department);
    }

    public abstract BigDecimal pay();

    public final String payrollLine() {
        return id + " " + name + " (" + department + "): " + pay();
    }
}
