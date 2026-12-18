package pl.training.workshop.m2.s07_characterization;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s07 start")
final class StartTest extends CharacterizationContractTest {
    @Override
    protected PriceCalculation newPricing() {
        return new pl.training.workshop.m2.s07_characterization.start.LegacyPricing();
    }

    @Override
    protected DailyReport newReport(List<OrderRecord> orders) {
        return new pl.training.workshop.m2.s07_characterization.start.DailyOrdersReport(orders);
    }
}
