package pl.training.exercises.m2.ex05_loyalty_enrollment;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex05 start")
final class StartTest extends EnrollmentContractTest {
    @Override
    protected Enrollment newEnrollment(CustomerRepository customers, SmsGateway sms) {
        return new pl.training.exercises.m2.ex05_loyalty_enrollment.start.LoyaltyEnrollment(customers, sms);
    }
}
