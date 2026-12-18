package pl.training.workshop.m2.s07_characterization;

import java.time.Clock;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s07 step2")
final class Step2Test extends CharacterizationContractTest {
    @Override
    protected PriceCalculation newPricing() {
        return new pl.training.workshop.m2.s07_characterization.step2.Pricing();
    }

    @Override
    protected DailyReport newReport(List<OrderRecord> orders) {
        return new pl.training.workshop.m2.s07_characterization.step2.DailyOrdersReport(orders);
    }

    @Override
    protected boolean hasClockAndLocaleSeams() {
        return true;
    }

    @Override
    protected DailyReport newReport(List<OrderRecord> orders, Clock clock, Locale locale) {
        return new pl.training.workshop.m2.s07_characterization.step2.DailyOrdersReport(orders, clock, locale);
    }
}
