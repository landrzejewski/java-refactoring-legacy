package pl.training.workshop.m1.s03_debt_register;

import java.math.BigDecimal;

/** Kontrakt sceny: kwota do zapłaty w kasie. Nie zmieniaj go. */
public interface CheckoutCalculation {
    BigDecimal amountToPay(BigDecimal goods, int paidOrders);
}
