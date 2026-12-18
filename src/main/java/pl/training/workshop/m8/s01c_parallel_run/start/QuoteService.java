package pl.training.workshop.m8.s01c_parallel_run.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.CartLine;
import pl.training.workshop.m8.s01c_parallel_run.Mailer;
import pl.training.workshop.m8.s01c_parallel_run.QuoteResponse;
import pl.training.workshop.m8.s01c_parallel_run.QuoteStore;
import pl.training.workshop.m8.s01c_parallel_run.Quotes;

/**
 * Start: jedna metoda liczy ofertę, zapisuje ją i wysyła e-mail. Zapytanie i modyfikator są sklejone,
 * więc nowej reguły {@link CandidateQuoteRule} nie da się uruchomić „na próbę” obok starej - każde
 * wywołanie zapisałoby ofertę i wysłało drugi e-mail.
 */
public class QuoteService implements Quotes {
    private final QuoteStore store;
    private final Mailer mailer;
    private final Clock clock;

    public QuoteService(QuoteStore store, Mailer mailer, Clock clock) {
        this.store = store;
        this.mailer = mailer;
        this.clock = clock;
    }

    @Override
    public QuoteResponse quote(Cart cart) {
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
        store.save(quoteId, total);
        mailer.send(cart.email(), "Oferta " + quoteId, "Do zapłaty " + total + " zł");
        return new QuoteResponse(quoteId, total, validUntil);
    }
}
