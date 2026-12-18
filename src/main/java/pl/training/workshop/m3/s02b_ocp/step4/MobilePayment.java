package pl.training.workshop.m3.s02b_ocp.step4;

import java.math.BigDecimal;
import java.util.Currency;

import pl.training.workshop.m3.s02b_ocp.Receipt;

/**
 * Krok 4 - nowa funkcja, nie refaktoryzacja: płatność mobilna. Cała wiedza o nowej metodzie w jednej klasie;
 * istniejące klasy metod się nie zmieniają (OCP). Kasa dostaje jedną linię rejestracji.
 */
final class MobilePayment implements PaymentMethod {

    @Override
    public BigDecimal fee(BigDecimal amount) {
        return new BigDecimal("0.00");
    }

    @Override
    public boolean supports(Currency currency) {
        return currency.getCurrencyCode().equals("PLN");
    }

    @Override
    public Receipt pay(String orderId, BigDecimal amount) {
        return new Receipt(orderId, "MOB-" + orderId, amount.add(fee(amount)));
    }
}
