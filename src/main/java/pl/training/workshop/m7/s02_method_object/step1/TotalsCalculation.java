package pl.training.workshop.m7.s02_method_object.step1;

import java.math.BigDecimal;

import pl.training.workshop.m7.s02_method_object.Order;

/**
 * Obiekt metody (Extract Method Object), krok 1 z 4: klasa z polami dla parametru i zmiennych lokalnych
 * metody {@code totals}. Obiekt przechowuje stan JEDNEGO obliczenia, więc tworzy się go przy każdym wywołaniu.
 */
class TotalsCalculation {
    private final Order order;                      // parametr metody
    private BigDecimal net = BigDecimal.ZERO;       // dawne zmienne lokalne
    private BigDecimal handlingFee = BigDecimal.ZERO;
    private BigDecimal discount = BigDecimal.ZERO;
    private BigDecimal tax = BigDecimal.ZERO;
    private BigDecimal gross = BigDecimal.ZERO;
    private int discountedLines;

    TotalsCalculation(Order order) {
        this.order = order;
    }
}
