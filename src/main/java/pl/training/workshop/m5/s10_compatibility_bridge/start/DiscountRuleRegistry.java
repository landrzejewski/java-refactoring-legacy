package pl.training.workshop.m5.s10_compatibility_bridge.start;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s10_compatibility_bridge.DiscountCatalog;
import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/**
 * Start: rejestr ustala refleksją, jaki podtyp {@code Order} przyjmuje reguła. Szuka zadeklarowanych metod
 * {@code apply} z jednym parametrem typu zamówienia i rejestruje regułę dla typu tego parametru.
 *
 * <p>Działa, dopóki każda reguła ma dokładnie jedną taką metodę. To, ile metod {@code apply} jest w pliku klasy,
 * zależy jednak od kompilatora, a nie tylko od kodu źródłowego reguły (slajd „Metody pomostowe i refleksja”).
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
        for (Method method : rule.getClass().getDeclaredMethods()) {
            if (method.getName().equals("apply") && method.getParameterCount() == 1
                    && Order.class.isAssignableFrom(method.getParameterTypes()[0])) {
                registrations.add(new Registration(method.getParameterTypes()[0], rule, method));
            }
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
