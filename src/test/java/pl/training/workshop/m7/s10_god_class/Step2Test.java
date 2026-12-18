package pl.training.workshop.m7.s10_god_class;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s10 step2")
final class Step2Test extends GodClassContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m7.s10_god_class.step2.ShopManager();
    }
}
