package pl.training.exercises.m5.ex10_shipping_rule.solution;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex10_shipping_rule.Shipment;
import pl.training.exercises.m5.ex10_shipping_rule.SurchargeCatalog;

/** Katalog dopłat oparty na jawnym kontrakcie {@link ShippingRule}, bez odczytu metod refleksją. */
public class RuleCatalog implements SurchargeCatalog {
    private final List<ShippingRule<?>> rules = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RuleCatalog() {
    }

    public void register(ShippingRule<?> rule) {
        rules.add(rule);
    }

    /**
     * Wejście używane przez moduł magazynu - nie zmieniaj sygnatury.
     *
     * @deprecated użyj {@link #register(ShippingRule)}; zostaje dla klientów skompilowanych ze starą wersją
     *     (zmiana typu parametru to {@code NoSuchMethodError} u nich).
     */
    @Deprecated
    public void register(Object rule) {
        register((ShippingRule<?>) rule);
    }

    @Override
    public BigDecimal surchargeFor(Shipment shipment) {
        BigDecimal total = BigDecimal.ZERO;
        for (ShippingRule<?> rule : rules) {
            if (rule.supportedType().isInstance(shipment)) {
                total = total.add(apply(rule, shipment));
            }
        }
        return total;
    }

    @Override
    public List<String> supportedTypes() {
        return rules.stream()
                .map(rule -> rule.getClass().getSimpleName() + " -> " + rule.supportedType().getSimpleName())
                .sorted()
                .toList();
    }

    private static <T extends Shipment> BigDecimal apply(ShippingRule<T> rule, Shipment shipment) {
        return rule.surcharge(rule.supportedType().cast(shipment));
    }
}
