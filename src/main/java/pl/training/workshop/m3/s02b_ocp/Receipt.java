package pl.training.workshop.m3.s02b_ocp;

import java.math.BigDecimal;

/** Potwierdzenie płatności: referencja nadana przez metodę płatności i kwota pobrana razem z opłatą. */
public record Receipt(String orderId, String reference, BigDecimal charged) {
}
