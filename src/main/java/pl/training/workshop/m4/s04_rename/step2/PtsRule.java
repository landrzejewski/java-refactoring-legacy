package pl.training.workshop.m4.s04_rename.step2;

import pl.training.workshop.m4.s04_rename.Order;

/** Reguła mnożnika punktów. Implementację wybiera konfiguracja ({@code loyalty.points-rule}). */
public interface PtsRule {
    int multiplier(Order order);
}
