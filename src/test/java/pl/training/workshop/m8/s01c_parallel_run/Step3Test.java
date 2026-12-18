package pl.training.workshop.m8.s01c_parallel_run;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01c step3")
final class Step3Test extends ParallelRunContractTest {
    @Override
    protected Quotes quotes(QuoteStore store, Mailer mailer, Clock clock, ShadowReport report) {
        return pl.training.workshop.m8.s01c_parallel_run.step3.QuoteApplication.create(store, mailer, clock, report);
    }

    @Override
    protected boolean runsShadow() {
        return true;
    }
}
