package pl.training.exercises.m8.ex05_codemod_billing;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex05 start")
final class StartTest extends BillingMigrationContractTest {
    @Override
    protected Checkout checkout(Billing billing, Loyalty loyalty, Clock clock) {
        return pl.training.exercises.m8.ex05_codemod_billing.start.ShopBilling.create(billing, loyalty, clock);
    }
}
