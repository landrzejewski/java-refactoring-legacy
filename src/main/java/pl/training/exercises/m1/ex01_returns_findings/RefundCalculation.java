package pl.training.exercises.m1.ex01_returns_findings;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: kalkulacja zwrotu i informacja dla klienta. Nie zmieniaj go. */
public interface RefundCalculation {
    BigDecimal refund(BigDecimal paidPrice, BigDecimal catalogPrice, int qty, int daysSinceDelivery, boolean damaged);

    String customerNotice();
}
