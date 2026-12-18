package pl.training.workshop.m8.s01c_parallel_run.step3;

import java.time.Clock;

import pl.training.workshop.m8.s01c_parallel_run.Mailer;
import pl.training.workshop.m8.s01c_parallel_run.QuoteStore;
import pl.training.workshop.m8.s01c_parallel_run.Quotes;
import pl.training.workshop.m8.s01c_parallel_run.ShadowReport;

/** Składanie aplikacji. */
public final class QuoteApplication {
    private QuoteApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. Tryb cienia: raport zbiera wyniki porównania. */
    public static Quotes create(QuoteStore store, Mailer mailer, Clock clock, ShadowReport report) {
        return new ShadowQuoteHandler(new LegacyQuotePlanner(clock), new CandidateQuotePlanner(clock),
                new EffectExecutor(store, mailer), report);
    }
}
