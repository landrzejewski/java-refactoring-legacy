package pl.training.workshop.m8.s01c_parallel_run.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.CartLine;
import pl.training.workshop.m8.s01c_parallel_run.Effect;
import pl.training.workshop.m8.s01c_parallel_run.QuotePlan;
import pl.training.workshop.m8.s01c_parallel_run.QuoteResponse;

/**
 * Zapytanie wydzielone z {@code QuoteService.quote} (Separate Query from Modifier): ta sama reguła wyceny,
 * ale zamiast zapisywać i wysyłać, zwraca plan - odpowiedź i skutki w dotychczasowej kolejności.
 */
final class LegacyQuotePlanner implements QuotePlanner {
    private final Clock clock;

    LegacyQuotePlanner(Clock clock) {
        this.clock = clock;
    }

    @Override
    public QuotePlan plan(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        int items = 0;
        for (CartLine line : cart.lines()) {
            total = total.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
            if (!line.sku().startsWith("GIFT-")) {
                items += line.quantity(); // karty podarunkowe nie liczą się do rabatu
            }
        }
        if (items > 10) {
            total = total.multiply(new BigDecimal("0.95"));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);
        String quoteId = "OF-" + cart.cartId();
        Instant validUntil = clock.instant().plus(Duration.ofDays(7));
        return new QuotePlan(new QuoteResponse(quoteId, total, validUntil), List.of(
                new Effect.SaveQuote(quoteId, total),
                new Effect.SendEmail(cart.email(), "Oferta " + quoteId, "Do zapłaty " + total + " zł")));
    }
}
