package pl.training.workshop.m3.s06_yagni.step1;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Krok 1: kontrakt bez priorytetu. Kolejność wyznacza teraz lista w {@code TicketPricer}. Kontekst
 * to wciąż {@code Map<String, Object>}.
 */
public interface PricingRule {
    boolean appliesTo(Map<String, Object> context);

    BigDecimal apply(Map<String, Object> context, BigDecimal price);
}
