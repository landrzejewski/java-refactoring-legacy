package pl.training.workshop.m5.s10_compatibility_bridge.step1;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s10_compatibility_bridge.DiscountCatalog;
import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/**
 * Krok 1: typ zamówienia podaje reguła przez {@link DiscountRule#supportedType()}. Refleksja zostaje tylko do
 * wywołania metody, i to tej o dokładnie wskazanym typie parametru ({@code getMethod("apply", typ)}), a nie
 * „każdej metody apply, jaką znajdzie w pliku klasy”.
 */
public class DiscountRuleRegistry implements DiscountCatalog {
    private record Registration(Class<?> orderType, Object rule, Method apply) {
    }

    private final List<Registration> registrations = new ArrayList<>();

    /** Punkt wejścia używany przez testy i przez {@code PromoModule} - nie zmieniaj sygnatury. */
    public DiscountRuleRegistry() {
    }

    /** Wejście używane przez {@code PromoModule} - nie zmieniaj sygnatury. */
    public void register(Object rule) {
        Class<? extends Order> orderType = ((DiscountRule) rule).supportedType();
        try {
            registrations.add(new Registration(orderType, rule, rule.getClass().getMethod("apply", orderType)));
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("rule " + rule.getClass().getSimpleName() + " has no apply("
                    + orderType.getSimpleName() + ")", e);
        }
    }

    @Override
    public BigDecimal discountFor(Order order) {
        BigDecimal discount = BigDecimal.ZERO;
        for (Registration registration : registrations) {
            if (registration.orderType().isInstance(order)) {
                discount = discount.add(invoke(registration, order));
            }
        }
        return discount;
    }

    @Override
    public List<String> registrations() {
        return registrations.stream()
                .map(r -> r.rule().getClass().getSimpleName() + " -> " + r.orderType().getSimpleName())
                .sorted()
                .toList();
    }

    private static BigDecimal invoke(Registration registration, Order order) {
        try {
            return (BigDecimal) registration.apply().invoke(registration.rule(), order);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("rule " + registration.rule().getClass().getSimpleName() + " failed", e.getCause());
        }
    }
}
