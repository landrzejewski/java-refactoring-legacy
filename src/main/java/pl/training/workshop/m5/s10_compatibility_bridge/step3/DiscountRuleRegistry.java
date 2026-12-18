package pl.training.workshop.m5.s10_compatibility_bridge.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s10_compatibility_bridge.DiscountCatalog;
import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/**
 * Krok 3: nowe, typowane wejście {@code register(DiscountRule<?>)}. Stare {@code register(Object)} zostaje dla
 * {@code PromoModule}, skompilowanego z deskryptorem {@code register(Ljava/lang/Object;)V}: usunięcie go albo
 * zmiana typu parametru dałaby temu modułowi {@code NoSuchMethodError} w czasie działania (zgodność binarna),
 * zanim ktokolwiek skompiluje go ponownie. Oba przeciążenia mają spokrewnione typy parametrów, więc muszą
 * działać tak samo - stare tylko deleguje.
 */
public class DiscountRuleRegistry implements DiscountCatalog {
    private final List<DiscountRule<?>> rules = new ArrayList<>();

    /** Punkt wejścia używany przez testy i przez {@code PromoModule} - nie zmieniaj sygnatury. */
    public DiscountRuleRegistry() {
    }

    public void register(DiscountRule<?> rule) {
        rules.add(rule);
    }

    /**
     * Wejście używane przez {@code PromoModule} - nie zmieniaj sygnatury.
     *
     * @deprecated użyj {@link #register(DiscountRule)}; zostaje co najmniej na jedno wydanie dla klientów
     *     skompilowanych ze starą wersją.
     */
    @Deprecated
    public void register(Object rule) {
        register((DiscountRule<?>) rule);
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
