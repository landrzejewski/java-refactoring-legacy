package pl.training.workshop.m8.s01b_strangler_fig;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01b step1")
final class Step1Test extends StranglerContractTest {
    @Override
    protected ShopApi api(ShopDatabase db) {
        return pl.training.workshop.m8.s01b_strangler_fig.step1.ShopApplication.api(db);
    }

    @Override
    protected String expectedHandler(String operation) {
        return "legacy";
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01b_strangler_fig.step1";
    }
}
