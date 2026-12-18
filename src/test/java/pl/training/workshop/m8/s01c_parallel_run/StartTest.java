package pl.training.workshop.m8.s01c_parallel_run;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01c start")
final class StartTest extends ParallelRunContractTest {
    @Override
    protected Quotes quotes(QuoteStore store, Mailer mailer, Clock clock, ShadowReport report) {
        return pl.training.workshop.m8.s01c_parallel_run.start.QuoteApplication.create(store, mailer, clock, report);
    }

    @Override
    protected boolean runsShadow() {
        return false;
    }
}
