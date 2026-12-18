package pl.training.workshop.m4.s05_move;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s05 start")
final class StartTest extends BillingContractTest {
    @Override
    protected Billing newBilling(Mailer mailer) {
        return new pl.training.workshop.m4.s05_move.start.BillingModule(mailer);
    }
}
