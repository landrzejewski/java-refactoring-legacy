package pl.training.workshop.m8.s01c_parallel_run.step3;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.QuotePlan;
import pl.training.workshop.m8.s01c_parallel_run.QuoteResponse;
import pl.training.workshop.m8.s01c_parallel_run.Quotes;
import pl.training.workshop.m8.s01c_parallel_run.ShadowEvent;
import pl.training.workshop.m8.s01c_parallel_run.ShadowEvent.Kind;
import pl.training.workshop.m8.s01c_parallel_run.ShadowReport;

/**
 * Weryfikacja w cieniu (Parallel Run). Stary planer jest autorytatywny: jego odpowiedź trafia do klienta,
 * a jego skutki wykonuje się dokładnie raz. Nowy planer tylko liczy plan do porównania. Rozbieżności
 * i wyjątki nowej implementacji trafiają do raportu i nie dotykają klienta.
 */
final class ShadowQuoteHandler implements Quotes {
    private final QuotePlanner legacyPlanner;
    private final QuotePlanner newPlanner;
    private final EffectExecutor executor;
    private final ShadowReport report;

    ShadowQuoteHandler(QuotePlanner legacyPlanner, QuotePlanner newPlanner, EffectExecutor executor,
            ShadowReport report) {
        this.legacyPlanner = legacyPlanner;
        this.newPlanner = newPlanner;
        this.executor = executor;
        this.report = report;
    }

    @Override
    public QuoteResponse quote(Cart cart) {
        QuotePlan plan = legacyPlanner.plan(cart);                  // ścieżka autorytatywna
        try {
            QuotePlan shadow = newPlanner.plan(cart);               // cień: samo obliczenie
            Kind kind = comparable(plan).equals(comparable(shadow)) ? Kind.MATCH : Kind.MISMATCH;
            report.record(new ShadowEvent(kind, cart, plan, shadow, null));
        } catch (RuntimeException e) {
            report.record(new ShadowEvent(Kind.FAILURE, cart, plan, null, e.getMessage())); // błąd cienia nie dotyka klienta
        }
        executor.execute(plan.effects());                           // skutki wykonuje się jeden raz
        return plan.response();
    }

    /**
     * Plan bez pól niedeterministycznych. Termin ważności zależy od chwili odczytu zegara, a każdy planer
     * czyta go osobno - bez tego filtra każda oferta byłaby fałszywą rozbieżnością.
     */
    private static QuotePlan comparable(QuotePlan plan) {
        QuoteResponse response = plan.response();
        return new QuotePlan(new QuoteResponse(response.quoteId(), response.total(), null), plan.effects());
    }
}
