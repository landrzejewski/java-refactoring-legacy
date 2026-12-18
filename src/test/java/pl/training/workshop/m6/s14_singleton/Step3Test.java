package pl.training.workshop.m6.s14_singleton;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s14 step3")
final class Step3Test extends ShopServicesContractTest {
    @Override
    protected ShopServices newShop() {
        return new pl.training.workshop.m6.s14_singleton.step3.ShopAssembly();
    }

    @Override
    protected GrossPrices priceCalculatorWith(TaxRates rates) {
        return new pl.training.workshop.m6.s14_singleton.step3.PriceCalculator(rates);
    }

    @Override
    protected boolean sharesGlobalRegistry() {
        return false;
    }
}
