package pl.training.workshop.m2.s04_test_pyramid;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s04 step3 - testy jednostkowe ceny")
final class Step3PriceRulesTest extends PriceRulesUnitTest {
    @Override
    protected PriceRules newPriceRules() {
        return new pl.training.workshop.m2.s04_test_pyramid.step3.PriceCalculator();
    }
}
