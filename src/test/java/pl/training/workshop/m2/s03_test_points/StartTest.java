package pl.training.workshop.m2.s03_test_points;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s03 start")
final class StartTest extends TestPointsContractTest {
    @Override
    protected OrderConfirmations newService(VatRates rates, Mailer mailer) {
        return new pl.training.workshop.m2.s03_test_points.start.OrderConfirmationService(rates, mailer);
    }
}
