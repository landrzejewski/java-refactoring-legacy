package pl.training.exercises.m3.ex02a_customer_export;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex02a solution")
final class SolutionTest extends ExportsContractTest {
    @Override
    protected MarketingExport marketing() {
        return pl.training.exercises.m3.ex02a_customer_export.solution.Exports.forMarketing();
    }

    @Override
    protected GdprReport gdpr() {
        return pl.training.exercises.m3.ex02a_customer_export.solution.Exports.forGdpr();
    }

    /** Zmiana zlecona przez marketing: osobny commit i osobny test. */
    @Override
    protected boolean marketingGreetsByFirstName() {
        return true;
    }
}
