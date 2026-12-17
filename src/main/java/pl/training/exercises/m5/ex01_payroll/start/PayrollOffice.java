package pl.training.exercises.m5.ex01_payroll.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m5.ex01_payroll.PayrollService;

public class PayrollOffice implements PayrollService {

    private final Map<String, FullTimeEmployee> fullTimers = new HashMap<>();
    private final Map<String, Contractor> contractors = new HashMap<>();

    @Override
    public void hireFullTime(String id, String name, String department, BigDecimal monthlySalary) {
        if (fullTimers.containsKey(id) || contractors.containsKey(id)) {
            throw new IllegalArgumentException("Pracownik juz istnieje: " + id);
        }
        fullTimers.put(id, new FullTimeEmployee(id, name, department, monthlySalary));
    }

    @Override
    public void hireContractor(String id, String name, String department, BigDecimal hourlyRate) {
        if (fullTimers.containsKey(id) || contractors.containsKey(id)) {
            throw new IllegalArgumentException("Pracownik juz istnieje: " + id);
        }
        contractors.put(id, new Contractor(id, name, department, hourlyRate));
    }

    @Override
    public void logHours(String id, int hours) {
        if (fullTimers.containsKey(id)) {
            fullTimers.get(id).logHours(hours);
        } else if (contractors.containsKey(id)) {
            contractors.get(id).addHours(hours);
        } else {
            throw new IllegalArgumentException("Nieznany pracownik: " + id);
        }
    }

    @Override
    public String payslip(String id) {
        if (fullTimers.containsKey(id)) {
            return fullTimers.get(id).payrollLine();
        }
        if (contractors.containsKey(id)) {
            return contractors.get(id).payrollLine();
        }
        throw new IllegalArgumentException("Nieznany pracownik: " + id);
    }

    @Override
    public String departmentReport(String department) {
        List<String> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (FullTimeEmployee employee : fullTimers.values()) {
            if (employee.isInDepartment(department)) {
                lines.add(employee.payrollLine());
                total = total.add(employee.pay());
            }
        }
        for (Contractor contractor : contractors.values()) {
            if (contractor.worksIn(department)) {
                lines.add(contractor.payrollLine());
                total = total.add(contractor.pay());
            }
        }
        Collections.sort(lines);
        StringBuilder report = new StringBuilder("Dzial " + department + "\n");
        for (String line : lines) {
            report.append(line).append("\n");
        }
        report.append("Razem: ").append(total.setScale(2)).append("\n");
        return report.toString();
    }
}
