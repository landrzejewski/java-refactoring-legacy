package pl.training.workshop.m3.s01c_yagni.start;

import java.util.HashMap;
import java.util.Map;

/**
 * Rejestr wtyczek ładowanych po nazwie klasy. Koszt budowy już poniesiony, koszt utrzymania płaci każdy,
 * kto czyta kasę: refleksja, kontekst w mapie, konfiguracja w napisie (slajd 3.1 „Zasada YAGNI”).
 */
final class PaymentPluginRegistry {
    private final Map<String, PaymentPlugin> plugins = new HashMap<>();

    void loadFrom(String config, Map<String, Object> context) {
        for (String className : config.split(",")) {
            PaymentPlugin plugin = instantiate(className.trim());
            plugin.init(context);
            plugins.put(plugin.name(), plugin);
        }
    }

    PaymentPlugin find(String method) {
        PaymentPlugin plugin = plugins.get(method);
        if (plugin == null) {
            throw new IllegalArgumentException("unsupported payment method: " + method);
        }
        return plugin;
    }

    private static PaymentPlugin instantiate(String className) {
        try {
            return (PaymentPlugin) Class.forName(className).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot load payment plugin " + className, e);
        }
    }
}
