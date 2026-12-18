package pl.training.workshop.m6.s14_singleton;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s14 start")
final class StartTest extends ShopServicesContractTest {
    @Override
    protected ShopServices newShop() {
        return new pl.training.workshop.m6.s14_singleton.start.ShopAssembly();
    }
}
