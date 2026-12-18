package pl.training.workshop.m6.s14_singleton;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s14 step2")
final class Step2Test extends ShopServicesContractTest {
    @Override
    protected ShopServices newShop() {
        return new pl.training.workshop.m6.s14_singleton.step2.ShopAssembly();
    }

    @Override
    protected GrossPrices priceCalculatorWith(TaxRates rates) {
        return new pl.training.workshop.m6.s14_singleton.step2.PriceCalculator(rates);
    }
}
