package pl.training.exercises.m5.ex06_premium_customer.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

import pl.training.exercises.m5.ex06_premium_customer.Tier;

/**
 * Punkty lojalnościowe. Mnożnik pochodzi z pliku {@code loyalty.properties}. Klucze w pliku zostają bez zmian
 * ({@code Customer=1}, {@code PremiumCustomer=2}) - to konfiguracja produkcyjna - ale wyznacza je poziom klienta,
 * a nie jego klasa.
 */
class LoyaltyPoints {
    private final Properties rules;

    LoyaltyPoints(Properties rules) {
        this.rules = rules;
    }

    int pointsFor(Customer customer, BigDecimal amount) {
        String key = ruleKey(customer.tier());
        String multiplier = rules.getProperty(key);
        if (multiplier == null) {
            throw new IllegalStateException("no loyalty rule for " + key);
        }
        int fullTens = amount.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        return fullTens * Integer.parseInt(multiplier);
    }

    /** Dawne nazwy klas jako klucze konfiguracji. */
    private static String ruleKey(Tier tier) {
        return switch (tier) {
            case STANDARD -> "Customer";
            case PREMIUM -> "PremiumCustomer";
        };
    }
}
