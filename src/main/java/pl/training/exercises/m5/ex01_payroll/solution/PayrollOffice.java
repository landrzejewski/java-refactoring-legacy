package pl.training.exercises.m5.ex01_payroll.solution;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

import pl.training.exercises.m5.ex01_payroll.PayrollService;

public class PayrollOffice implements PayrollService {

    private final Map<String, StaffMember> staff = new TreeMap<>();

    @Override
    public void hireFullTime(String id, String name, String department, BigDecimal monthlySalary) {
        hire(new FullTimeEmployee(id, name, department, monthlySalary));
    }

    @Override
    public void hireContractor(String id, String name, String department, BigDecimal hourlyRate) {
        hire(new Contractor(id, name, department, hourlyRate));
    }

    @Override
    public void logHours(String id, int hours) {
        find(id).logHours(hours);
    }

    @Override
    public String payslip(String id) {
        return find(id).payrollLine();
    }

    @Override
    public String departmentReport(String department) {
        StringBuilder report = new StringBuilder("Dzial " + department + "\n");
        BigDecimal total = BigDecimal.ZERO;
        for (StaffMember member : staff.values()) {
            if (member.worksIn(department)) {
                report.append(member.payrollLine()).append("\n");
                total = total.add(member.pay());
            }
        }
        return report.append("Razem: ").append(total.setScale(2)).append("\n").toString();
    }

    private void hire(StaffMember member) {
        if (staff.containsKey(member.getId())) {
            throw new IllegalArgumentException("Pracownik juz istnieje: " + member.getId());
        }
        staff.put(member.getId(), member);
    }

    private StaffMember find(String id) {
        StaffMember member = staff.get(id);
        if (member == null) {
            throw new IllegalArgumentException("Nieznany pracownik: " + id);
        }
        return member;
    }
}
