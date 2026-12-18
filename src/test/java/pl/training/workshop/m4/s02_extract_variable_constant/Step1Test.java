package pl.training.workshop.m4.s02_extract_variable_constant;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s02 step1")
final class Step1Test extends PricingContractTest {
    @Override
    protected Pricing newPricer(QuoteNumbers numbers) {
        return new pl.training.workshop.m4.s02_extract_variable_constant.step1.OrderPricer(numbers);
    }
}
