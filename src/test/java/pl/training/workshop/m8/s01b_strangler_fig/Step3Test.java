package pl.training.workshop.m8.s01b_strangler_fig;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01b step3")
final class Step3Test extends StranglerContractTest {
    @Override
    protected ShopApi api(ShopDatabase db) {
        return pl.training.workshop.m8.s01b_strangler_fig.step3.ShopApplication.api(db);
    }

    @Override
    protected String expectedHandler(String operation) {
        return operation.equals("cancelOrder") ? "legacy" : "orders-v2";
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01b_strangler_fig.step3";
    }
}
