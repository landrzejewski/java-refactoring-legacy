package pl.training.workshop.m2.s07_characterization;

import java.time.Clock;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s07 step1")
final class Step1Test extends CharacterizationContractTest {
    @Override
    protected PriceCalculation newPricing() {
        return new pl.training.workshop.m2.s07_characterization.step1.LegacyPricing();
    }

    @Override
    protected DailyReport newReport(List<OrderRecord> orders) {
        return new pl.training.workshop.m2.s07_characterization.step1.DailyOrdersReport(orders);
    }

    @Override
    protected boolean hasClockAndLocaleSeams() {
        return true;
    }

    @Override
    protected DailyReport newReport(List<OrderRecord> orders, Clock clock, Locale locale) {
        return new pl.training.workshop.m2.s07_characterization.step1.DailyOrdersReport(orders, clock, locale);
    }
}
