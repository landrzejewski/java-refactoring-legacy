package pl.training.exercises.m6.ex06_shipping_quote_decorator.solution;

import java.math.BigDecimal;

/**
 * Komponent: wycena przesyłki. {@link #collectsPayment()} zastępuje pytanie o flagę pobrania - po opakowaniu
 * {@code instanceof CashOnDelivery} nie zadziała, gdy pobranie jest pod dostawą w sobotę.
 */
public interface Quote {
    BigDecimal price();

    String summary();

    boolean collectsPayment();
}
