package pl.training.workshop.m3.s06_yagni.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s06_yagni.TicketQuote;

/**
 * Krok 2: kontrakt na typowanych danych, bez rzutowań z {@code Map<String, Object>}.
 */
public interface PricingRule {
    boolean appliesTo(TicketQuote quote);

    BigDecimal apply(BigDecimal price);
}
