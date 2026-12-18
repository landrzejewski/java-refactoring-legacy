package pl.training.workshop.m1.s03_debt_register;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s03 step2")
final class Step2Test extends LoyaltyCopiesContractTest {
    @Override
    protected CartSummaryView cart() {
        return new pl.training.workshop.m1.s03_debt_register.step2.CartSummary();
    }

    @Override
    protected CheckoutCalculation checkout() {
        return new pl.training.workshop.m1.s03_debt_register.step2.CheckoutService();
    }

    @Override
    protected InvoiceLines invoice() {
        return new pl.training.workshop.m1.s03_debt_register.step2.InvoiceIssuer();
    }
}
