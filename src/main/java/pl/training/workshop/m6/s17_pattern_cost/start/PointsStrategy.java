package pl.training.workshop.m6.s17_pattern_cost.start;

import java.math.BigDecimal;

/**
 * Strategia naliczania punktów. Powstała „na zapas”, gdy planowano programy partnerskie z innymi regułami.
 * Od trzech lat ma jedną implementację, a jej jedyna metoda powtarza metodę tej implementacji.
 */
interface PointsStrategy {
    int points(BigDecimal amount);
}
