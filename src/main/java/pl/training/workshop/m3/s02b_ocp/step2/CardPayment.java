package pl.training.workshop.m3.s02b_ocp.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Set;

/** Płatność kartą: cała wiedza o tej metodzie trafia tutaj operacja po operacji. */
final class CardPayment implements PaymentMethod {
    private static final BigDecimal RATE = new BigDecimal("0.015");
    private static final Set<String> CURRENCIES = Set.of("PLN", "EUR", "USD");

    @Override
    public BigDecimal fee(BigDecimal amount) {
        return amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean supports(Currency currency) {
        return CURRENCIES.contains(currency.getCurrencyCode());
    }
}
