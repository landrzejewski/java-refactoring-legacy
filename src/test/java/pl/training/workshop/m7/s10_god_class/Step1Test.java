package pl.training.workshop.m7.s10_god_class;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s10 step1")
final class Step1Test extends GodClassContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m7.s10_god_class.step1.ShopManager();
    }
}
