package pl.training.exercises.m3.ex02a_customer_export;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex02a start")
final class StartTest extends ExportsContractTest {
    @Override
    protected MarketingExport marketing() {
        return pl.training.exercises.m3.ex02a_customer_export.start.Exports.forMarketing();
    }

    @Override
    protected GdprReport gdpr() {
        return pl.training.exercises.m3.ex02a_customer_export.start.Exports.forGdpr();
    }
}
