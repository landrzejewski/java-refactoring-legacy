package pl.training.workshop.m4.s05_move;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s05 step4")
final class Step4Test extends BillingContractTest {
    @Override
    protected Billing newBilling(Mailer mailer) {
        return new pl.training.workshop.m4.s05_move.step4.BillingModule(mailer);
    }
}
