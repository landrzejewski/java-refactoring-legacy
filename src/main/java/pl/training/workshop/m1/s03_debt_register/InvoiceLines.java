package pl.training.workshop.m1.s03_debt_register;

import java.math.BigDecimal;

/** Kontrakt sceny: linia rabatu na fakturze (pusta, gdy rabatu nie ma). Nie zmieniaj go. */
public interface InvoiceLines {
    String discountLine(BigDecimal goods, int paidOrders);
}
