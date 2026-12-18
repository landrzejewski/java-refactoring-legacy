package pl.training.workshop.m1.s03_debt_register;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s03 step3")
final class Step3Test extends LoyaltyCopiesContractTest {
    @Override
    protected CartSummaryView cart() {
        return new pl.training.workshop.m1.s03_debt_register.step3.CartSummary();
    }

    @Override
    protected CheckoutCalculation checkout() {
        return new pl.training.workshop.m1.s03_debt_register.step3.CheckoutService();
    }

    @Override
    protected InvoiceLines invoice() {
        return new pl.training.workshop.m1.s03_debt_register.step3.InvoiceIssuer();
    }
}
