package pl.training.exercises.m2.ex05_loyalty_enrollment;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

@DisplayName("m2/ex05 solution")
final class SolutionTest extends EnrollmentContractTest {
    @Override
    protected Enrollment newEnrollment(CustomerRepository customers, SmsGateway sms) {
        return new pl.training.exercises.m2.ex05_loyalty_enrollment.solution.LoyaltyEnrollment(customers, sms);
    }

    @Test
    @DisplayName("fałszywy alarm: przemockowany test pęka na rozwiązaniu (jeden odczyt zamiast trzech)")
    void overmockedTestRaisesFalseAlarm() {
        assertThrows(AssertionFailedError.class, () -> OvermockedEnrollmentTest.run(
                pl.training.exercises.m2.ex05_loyalty_enrollment.solution.LoyaltyEnrollment::new));
    }
}
