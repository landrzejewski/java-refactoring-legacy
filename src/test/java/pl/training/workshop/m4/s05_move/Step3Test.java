package pl.training.workshop.m4.s05_move;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s05 step3")
final class Step3Test extends BillingContractTest {
    @Override
    protected Billing newBilling(Mailer mailer) {
        return new pl.training.workshop.m4.s05_move.step3.BillingModule(mailer);
    }
}
