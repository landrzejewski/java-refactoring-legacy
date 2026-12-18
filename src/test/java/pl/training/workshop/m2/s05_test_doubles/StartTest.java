package pl.training.workshop.m2.s05_test_doubles;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s05 start")
final class StartTest extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout(TaxRates rates, OrderRepository orders, MailSender mails,
            PaymentGateway payments) {
        return new pl.training.workshop.m2.s05_test_doubles.start.CheckoutService(rates, orders, mails, payments);
    }
}
