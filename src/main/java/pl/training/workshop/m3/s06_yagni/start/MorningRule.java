package pl.training.workshop.m3.s06_yagni.start;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Map;

/**
 * Start: plugin "seans poranny -5.00". Priorytet 10 i odczyt godziny z mapy kontekstu przez
 * rzutowanie istnieją tylko dlatego, że wymaga tego silnik.
 */
public final class MorningRule implements PricingRule {
    @Override
    public int priority() {
        return 10;
    }

    @Override
    public boolean appliesTo(Map<String, Object> context) {
        return ((LocalTime) context.get("start")).getHour() < 12;
    }

    @Override
    public BigDecimal apply(Map<String, Object> context, BigDecimal price) {
        return price.subtract(new BigDecimal("5.00"));
    }
}
