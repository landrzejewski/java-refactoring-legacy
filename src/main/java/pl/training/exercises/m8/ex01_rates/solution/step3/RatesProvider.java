package pl.training.exercises.m8.ex01_rates.solution.step3;

import java.util.Map;

import pl.training.exercises.m8.ex01_rates.solution.ApiExchangeRates;
import pl.training.exercises.m8.ex01_rates.solution.ExchangeRates;
import pl.training.exercises.m8.ex01_rates.supplier.RatesApiClient;

/**
 * Krok 3: przełącznik implementacji w jednym miejscu, czytany z konfiguracji ({@value #CONFIG_KEY}).
 * Domyślnie LEGACY, więc wdrożenie nowego kodu nie zmienia zachowania. Do usunięcia w kroku 5.
 */
public enum RatesProvider {

    LEGACY,
    API;

    public static final String CONFIG_KEY = "rates.provider";

    public static RatesProvider from(Map<String, String> config) {
        String value = config.getOrDefault(CONFIG_KEY, "legacy");
        return switch (value) {
            case "legacy" -> LEGACY;
            case "api" -> API;
            default -> throw new IllegalArgumentException("Nieznany dostawca kursow: " + value);
        };
    }

    public ExchangeRates create() {
        return switch (this) {
            case LEGACY -> new LegacyExchangeRates();
            case API -> new ApiExchangeRates(new RatesApiClient());
        };
    }
}
