package pl.training.workshop.m3.s05_away_from_pattern;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s05 start")
final class StartTest extends CheckoutContractTest {
    @Override
    protected Checkout checkout(PaymentGateway gateway) {
        return new pl.training.workshop.m3.s05_away_from_pattern.start.ShopCheckout(gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s05_away_from_pattern.start";
    }

    @Override
    protected int typesInVariant() {
        return 5;
    }
}
