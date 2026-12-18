package pl.training.exercises.m7.ex06_money_clump.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Kwota z walutą - obiekt wartości dla zlepka {@code (BigDecimal amount, String currency)}.
 *
 * <p>Celowo BEZ sprawdzania w konstruktorze. Bramka ma trzy różne reguły: {@code charge} wymaga dodatniej kwoty
 * i waluty, {@code authorize} tylko waluty, a {@code refund} niczego (korekty z ujemną kwotą). Walidacja
 * w konstruktorze zmieniłaby kontrakt {@code refund} i kolejność błędów w {@code charge}. Jeśli właściciel bramki
 * ją zatwierdzi, to jako osobny commit z testem (slajd 7.6, krok 5).
 */
public record Money(BigDecimal amount, String currency) {

    /** Postać w dzienniku bramki: kwota ze skalą 2 i kod waluty. Dotąd powtórzona w trzech metodach. */
    String formatted() {
        return amount.setScale(2, RoundingMode.HALF_UP) + " " + currency;
    }

    boolean hasKnownCurrency() {
        return currency != null && currency.length() == 3;
    }
}
