package pl.training.workshop.m3.s05_away_from_pattern;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s05 step2")
final class Step2Test extends CheckoutContractTest {
    @Override
    protected Checkout checkout(PaymentGateway gateway) {
        return new pl.training.workshop.m3.s05_away_from_pattern.step2.ShopCheckout(gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s05_away_from_pattern.step2";
    }

    @Override
    protected int typesInVariant() {
        return 3;
    }
}
