package pl.training.workshop.m8.s01c_parallel_run.step1;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.QuotePlan;
import pl.training.workshop.m8.s01c_parallel_run.QuoteResponse;
import pl.training.workshop.m8.s01c_parallel_run.Quotes;

/**
 * Krok 1: zapytanie oddzielone od modyfikatora. Planer decyduje, wykonawca wykonuje skutki raz, a klient
 * dostaje odpowiedź z planu. Zachowanie jest takie samo jak w start.
 */
public class QuoteService implements Quotes {
    private final QuotePlanner planner;
    private final EffectExecutor executor;

    QuoteService(QuotePlanner planner, EffectExecutor executor) {
        this.planner = planner;
        this.executor = executor;
    }

    @Override
    public QuoteResponse quote(Cart cart) {
        QuotePlan plan = planner.plan(cart);
        executor.execute(plan.effects());
        return plan.response();
    }
}
