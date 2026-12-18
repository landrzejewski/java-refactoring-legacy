package pl.training.workshop.m5.s10_compatibility_bridge.step2;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s10_compatibility_bridge.DiscountCatalog;
import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/**
 * Krok 2: rejestr przechowuje reguły jako {@code DiscountRule<?>} i woła je przez interfejs, bez refleksji.
 * Rzutowanie zamówienia na obsługiwany typ wykonuje {@code supportedType().cast(...)}; metoda pomostowa
 * w klasie reguły jest dla rejestru niewidoczna.
 */
public class DiscountRuleRegistry implements DiscountCatalog {
    private final List<DiscountRule<?>> rules = new ArrayList<>();

    /** Punkt wejścia używany przez testy i przez {@code PromoModule} - nie zmieniaj sygnatury. */
    public DiscountRuleRegistry() {
    }

    /** Wejście używane przez {@code PromoModule} - nie zmieniaj sygnatury. */
    public void register(Object rule) {
        rules.add((DiscountRule<?>) rule);
    }

    @Override
    public BigDecimal discountFor(Order order) {
        BigDecimal discount = BigDecimal.ZERO;
        for (DiscountRule<?> rule : rules) {
            if (rule.supportedType().isInstance(order)) {
                discount = discount.add(applyTo(rule, order));
            }
        }
        return discount;
    }

    @Override
    public List<String> registrations() {
        return rules.stream()
                .map(rule -> rule.getClass().getSimpleName() + " -> " + rule.supportedType().getSimpleName())
                .sorted()
                .toList();
    }

    // metoda generyczna „chwyta” typ T z DiscountRule<?>, żeby wywołanie apply było bezpieczne typowo
    private static <T extends Order> BigDecimal applyTo(DiscountRule<T> rule, Order order) {
        return rule.apply(rule.supportedType().cast(order));
    }
}
