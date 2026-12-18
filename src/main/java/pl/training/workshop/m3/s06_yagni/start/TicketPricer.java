package pl.training.workshop.m3.s06_yagni.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m3.s06_yagni.TicketQuote;

/**
 * Start: spekulatywny silnik reguł cenowych. Rejestr pluginów ({@link RuleRegistry}), konfiguracja
 * napisem {@code "morning,vip"}, priorytety i kontekst {@code Map<String, Object>}. Wszystko dla
 * dokładnie dwóch reguł (poranek -5.00, VIP +10.00), które nie zależą od kolejności.
 * <p>Dlaczego to boli: każdy, kto czyta cenę biletu, musi przejść przez pięć klas. Literówka w
 * konfiguracji ({@code "vlp"}) wybucha dopiero w czasie działania programu, a literówka w kluczu
 * mapy daje {@code null} albo {@code ClassCastException} w regule. Drugi konstruktor przyjmuje
 * rejestr i napis, ale nikt go nie woła.
 * <p>Gdzie patrzeć: przejdź pięć pytań ze slajdu o YAGNI. Ile wariantów istnieje dziś? Kto korzysta z
 * konfiguracji napisem? Ile kosztowałoby usunięcie tego mechanizmu?
 */
public final class TicketPricer {
    private final RuleRegistry registry;
    private final String activeRules;

    public TicketPricer() {
        this(RuleRegistry.withDefaults(), "morning,vip"); // "vlp" skompiluje się bez słowa
    }

    public TicketPricer(RuleRegistry registry, String activeRules) {
        this.registry = registry;
        this.activeRules = activeRules;
    }

    public BigDecimal price(TicketQuote quote) {
        Map<String, Object> context = new HashMap<>();
        context.put("format", quote.format());
        context.put("start", quote.start());
        context.put("row", quote.row());
        context.put("vipFromRow", quote.vipFromRow());
        BigDecimal price = basePrice(quote.format());
        for (PricingRule rule : registry.resolve(activeRules)) {
            if (rule.appliesTo(context)) {
                price = rule.apply(context, price);
            }
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal basePrice(String format) {
        return switch (format) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
    }
}
