package pl.training.workshop.m8.s01c_parallel_run.step2;

import java.time.Clock;

import pl.training.workshop.m8.s01c_parallel_run.Mailer;
import pl.training.workshop.m8.s01c_parallel_run.QuoteStore;
import pl.training.workshop.m8.s01c_parallel_run.Quotes;
import pl.training.workshop.m8.s01c_parallel_run.ShadowReport;

/** Składanie aplikacji. */
public final class QuoteApplication {
    private QuoteApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. Raport nie jest jeszcze używany. */
    public static Quotes create(QuoteStore store, Mailer mailer, Clock clock, ShadowReport report) {
        return new QuoteService(new LegacyQuotePlanner(clock), new EffectExecutor(store, mailer));
    }
}
