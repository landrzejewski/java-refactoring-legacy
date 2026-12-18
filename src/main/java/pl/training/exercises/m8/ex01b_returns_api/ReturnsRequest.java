package pl.training.exercises.m8.ex01b_returns_api;

import java.util.LinkedHashMap;
import java.util.Map;

/** Wywołanie API zwrotów: nazwa operacji i parametry tekstowe. */
public record ReturnsRequest(String operation, Map<String, String> params) {

    public static ReturnsRequest of(String operation, String... keysAndValues) {
        Map<String, String> params = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            params.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return new ReturnsRequest(operation, Map.copyOf(params));
    }

    public String param(String name) {
        return params.get(name);
    }
}
