package pl.training.workshop.m6.s17_pattern_cost;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: operacje modułu lojalności, przez które testy rozmawiają z każdym wariantem.
 * Nie zmieniaj go - wzorce usuwamy wewnątrz pakietów wariantów.
 */
public interface Loyalty {
    /** Punkty za opłacone zamówienie. */
    int pointsForOrder(Tier tier, BigDecimal total);

    /** Punkty odbierane przy zwrocie (liczba ujemna albo zero). */
    int pointsForReturn(Tier tier, BigDecimal refund);

    /** Jednorazowy bonus za awans na dany poziom. */
    int tierBonus(Tier tier);
}
