package pl.training.exercises.m5.ex06_premium_customer.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

/**
 * Punkty lojalnościowe. Mnożnik pochodzi z pliku {@code loyalty.properties}, kluczowanego nazwą klasy klienta:
 * {@code Customer=1}, {@code PremiumCustomer=2}.
 */
class LoyaltyPoints {
    private final Properties rules;

    LoyaltyPoints(Properties rules) {
        this.rules = rules;
    }

    int pointsFor(Customer customer, BigDecimal amount) {
        String key = customer.getClass().getSimpleName();
        String multiplier = rules.getProperty(key);
        if (multiplier == null) {
            throw new IllegalStateException("no loyalty rule for " + key);
        }
        int fullTens = amount.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        return fullTens * Integer.parseInt(multiplier);
    }
}
