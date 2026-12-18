package pl.training.exercises.m5.ex10_shipping_rule.start;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex10_shipping_rule.Shipment;
import pl.training.exercises.m5.ex10_shipping_rule.SurchargeCatalog;

/**
 * Katalog dopłat. Typ przesyłki obsługiwany przez regułę odczytuje refleksją: każda zadeklarowana metoda
 * {@code surcharge} z jednym parametrem typu przesyłki to jedna pozycja katalogu.
 */
public class RuleCatalog implements SurchargeCatalog {
    private record Entry(Class<?> shipmentType, Object rule, Method surcharge) {
    }

    private final List<Entry> entries = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RuleCatalog() {
    }

    /** Wejście używane przez moduł magazynu - nie zmieniaj sygnatury. */
    public void register(Object rule) {
        for (Method method : rule.getClass().getDeclaredMethods()) {
            if (method.getName().equals("surcharge") && method.getParameterCount() == 1
                    && Shipment.class.isAssignableFrom(method.getParameterTypes()[0])) {
                entries.add(new Entry(method.getParameterTypes()[0], rule, method));
            }
        }
    }

    @Override
    public BigDecimal surchargeFor(Shipment shipment) {
        BigDecimal total = BigDecimal.ZERO;
        for (Entry entry : entries) {
            if (entry.shipmentType().isInstance(shipment)) {
                try {
                    total = total.add((BigDecimal) entry.surcharge().invoke(entry.rule(), shipment));
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new IllegalStateException("rule " + entry.rule().getClass().getSimpleName() + " failed", e);
                }
            }
        }
        return total;
    }

    @Override
    public List<String> supportedTypes() {
        return entries.stream()
                .map(e -> e.rule().getClass().getSimpleName() + " -> " + e.shipmentType().getSimpleName())
                .sorted()
                .toList();
    }
}
