package pl.training.workshop.m8.s01c_parallel_run.step2;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.Effect;
import pl.training.workshop.m8.s01c_parallel_run.QuotePlan;
import pl.training.workshop.m8.s01c_parallel_run.QuoteResponse;

/**
 * Drugi planer: nowa reguła wyceny w tym samym kształcie planu. Też nie ma dostępu do infrastruktury,
 * więc można go wywołać obok starego bez żadnych skutków. Na razie nikt go nie woła.
 */
final class CandidateQuotePlanner implements QuotePlanner {
    private final CandidateQuoteRule rule = new CandidateQuoteRule();
    private final Clock clock;

    CandidateQuotePlanner(Clock clock) {
        this.clock = clock;
    }

    @Override
    public QuotePlan plan(Cart cart) {
        BigDecimal total = rule.total(cart);
        String quoteId = "OF-" + cart.cartId();
        Instant validUntil = clock.instant().plus(Duration.ofDays(7));
        return new QuotePlan(new QuoteResponse(quoteId, total, validUntil), List.of(
                new Effect.SaveQuote(quoteId, total),
                new Effect.SendEmail(cart.email(), "Oferta " + quoteId, "Do zapłaty " + total + " zł")));
    }
}
