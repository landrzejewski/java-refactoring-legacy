package pl.training.exercises.m7.ex01_payroll_tax.solution;

import pl.training.exercises.m7.ex01_payroll_tax.PayrollInput;

/**
 * Dane pracownika, które wpływają na pasek. {@code student} zostaje zwykłą daną (status z kadr),
 * a dawne flagi sterujące stały się typami o nazwanych wartościach.
 */
public record Employee(int age, boolean student, IncomeCosts costs, Filing filing, Ppk ppk) {

    private static final int YOUTH_AGE_LIMIT = 26;

    static Employee of(PayrollInput input) {
        return new Employee(input.age(), input.student(),
                input.commuter() ? IncomeCosts.COMMUTER : IncomeCosts.STANDARD,
                input.jointFiling() ? Filing.JOINT : Filing.INDIVIDUAL,
                input.ppk() ? Ppk.ENROLLED : Ppk.NOT_ENROLLED);
    }

    static Employee intern(int age) {
        return new Employee(age, true, IncomeCosts.STANDARD, Filing.INDIVIDUAL, Ppk.NOT_ENROLLED);
    }

    boolean young() {
        return age < YOUTH_AGE_LIMIT;
    }

    boolean exemptFromContributions() {
        return student && young();
    }
}
