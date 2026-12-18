package pl.training.workshop.m3.s02b_ocp.step3;

import java.math.BigDecimal;
import java.util.Currency;

import pl.training.workshop.m3.s02b_ocp.Receipt;

/** Przelew bankowy: cała wiedza o tej metodzie trafia tutaj operacja po operacji. */
final class BankTransfer implements PaymentMethod {
    private static final BigDecimal FLAT_FEE = new BigDecimal("1.00");

    @Override
    public BigDecimal fee(BigDecimal amount) {
        return FLAT_FEE;
    }

    @Override
    public boolean supports(Currency currency) {
        return currency.getCurrencyCode().equals("PLN");
    }

    @Override
    public Receipt pay(String orderId, BigDecimal amount) {
        return new Receipt(orderId, "TR/" + orderId, amount.add(fee(amount)));
    }
}
