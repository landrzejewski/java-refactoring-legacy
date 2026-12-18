package pl.training.workshop.m3.s02b_ocp.step2;

import java.math.BigDecimal;
import java.util.Currency;

/** Krok 2: druga przeniesiona operacja. */
interface PaymentMethod {
    BigDecimal fee(BigDecimal amount);

    boolean supports(Currency currency);
}
