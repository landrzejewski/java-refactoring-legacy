package pl.training.workshop.m1.s03_debt_register;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s03 start")
final class StartTest extends LoyaltyCopiesContractTest {
    @Override
    protected CartSummaryView cart() {
        return new pl.training.workshop.m1.s03_debt_register.start.CartSummary();
    }

    @Override
    protected CheckoutCalculation checkout() {
        return new pl.training.workshop.m1.s03_debt_register.start.CheckoutService();
    }

    @Override
    protected InvoiceLines invoice() {
        return new pl.training.workshop.m1.s03_debt_register.start.InvoiceIssuer();
    }
}
