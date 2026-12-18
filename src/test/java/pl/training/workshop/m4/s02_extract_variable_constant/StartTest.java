package pl.training.workshop.m4.s02_extract_variable_constant;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s02 start")
final class StartTest extends PricingContractTest {
    @Override
    protected Pricing newPricer(QuoteNumbers numbers) {
        return new pl.training.workshop.m4.s02_extract_variable_constant.start.OrderPricer(numbers);
    }
}
