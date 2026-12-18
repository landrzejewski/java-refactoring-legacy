package pl.training.workshop.m1.s03_debt_register;

import java.math.BigDecimal;

/** Kontrakt sceny: baner w koszyku. Nie zmieniaj go. */
public interface CartSummaryView {
    String banner(BigDecimal goods, int paidOrders);
}
