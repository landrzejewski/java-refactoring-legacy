package pl.training.workshop.m8.s01b_strangler_fig;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01b step2")
final class Step2Test extends StranglerContractTest {
    @Override
    protected ShopApi api(ShopDatabase db) {
        return pl.training.workshop.m8.s01b_strangler_fig.step2.ShopApplication.api(db);
    }

    @Override
    protected String expectedHandler(String operation) {
        return operation.equals("placeOrder") ? "orders-v2" : "legacy";
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01b_strangler_fig.step2";
    }
}
