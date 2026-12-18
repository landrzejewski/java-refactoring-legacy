package pl.training.workshop.m3.s01c_yagni;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: płatność za zamówienie wybraną metodą. Sklep obsługuje dziś jedną metodę: {@code "card"}.
 * Nie zmieniaj.
 */
public interface Payments {
    /**
     * @return {@code "PAID <orderId> <transactionId>"}
     * @throws IllegalArgumentException {@code "unsupported payment method: <method>"} albo
     *                                  {@code "amount must be positive: <amount>"}
     */
    String pay(String orderId, BigDecimal amount, String method);
}
