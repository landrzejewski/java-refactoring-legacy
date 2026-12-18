package pl.training.workshop.m8.s01b_strangler_fig;

import java.util.LinkedHashMap;
import java.util.Map;

/** Wywołanie API sklepu: nazwa operacji i parametry tekstowe, jak w starym protokole. */
public record Request(String operation, Map<String, String> params) {

    /** {@code Request.of("placeOrder", "customer", "C1", "sku", "BOOK-1")} - pary klucz, wartość. */
    public static Request of(String operation, String... keysAndValues) {
        Map<String, String> params = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            params.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return new Request(operation, Map.copyOf(params));
    }

    public String param(String name) {
        return params.get(name);
    }
}
