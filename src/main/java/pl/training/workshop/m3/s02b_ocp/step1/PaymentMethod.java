package pl.training.workshop.m3.s02b_ocp.step1;

import java.math.BigDecimal;

/** Krok 1: najwęższy interfejs - tylko pierwsza przeniesiona operacja. */
interface PaymentMethod {
    BigDecimal fee(BigDecimal amount);
}
