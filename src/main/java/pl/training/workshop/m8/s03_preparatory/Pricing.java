package pl.training.workshop.m8.s03_preparatory;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: kwota do zapłaty za koszyk. Nie zmieniaj. Punkt wejścia wariantu:
 * {@code CheckoutPricing.create(Clock clock)}.
 */
public interface Pricing {
    BigDecimal total(Cart cart);
}
