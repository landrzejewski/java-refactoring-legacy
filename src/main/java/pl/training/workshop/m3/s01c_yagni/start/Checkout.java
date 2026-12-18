package pl.training.workshop.m3.s01c_yagni.start;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m3.s01c_yagni.CardGateway;
import pl.training.workshop.m3.s01c_yagni.Payments;

/** Kasa sklepu. Płaci przez rejestr wtyczek, choć wtyczka jest jedna. */
public final class Checkout implements Payments {
    private final PaymentPluginRegistry registry = new PaymentPluginRegistry();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Checkout(CardGateway gateway) {
        registry.loadFrom(PluginConfig.PLUGINS, Map.of("cardGateway", gateway));
    }

    @Override
    public String pay(String orderId, BigDecimal amount, String method) {
        return registry.find(method).pay(orderId, amount);
    }
}
