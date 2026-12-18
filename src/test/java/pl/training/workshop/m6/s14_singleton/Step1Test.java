package pl.training.workshop.m6.s14_singleton;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s14 step1")
final class Step1Test extends ShopServicesContractTest {
    @Override
    protected ShopServices newShop() {
        return new pl.training.workshop.m6.s14_singleton.step1.ShopAssembly();
    }

    @Override
    protected GrossPrices priceCalculatorWith(TaxRates rates) {
        return new pl.training.workshop.m6.s14_singleton.step1.PriceCalculator(rates);
    }
}
