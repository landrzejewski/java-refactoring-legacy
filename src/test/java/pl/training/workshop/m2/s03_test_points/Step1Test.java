package pl.training.workshop.m2.s03_test_points;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s03 step1")
final class Step1Test extends TestPointsContractTest {
    @Override
    protected OrderConfirmations newService(VatRates rates, Mailer mailer) {
        return new pl.training.workshop.m2.s03_test_points.step1.OrderConfirmationService(rates, mailer);
    }
}
