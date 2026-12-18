package pl.training.exercises.m7.ex06_money_clump.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Bramka płatności sklepu. Każda operacja przyjmuje ten sam zlepek: kwota i waluta osobno, a obok
 * identyfikator zamówienia - też {@code String}, jak waluta. Sprawdzanie danych jest w każdej metodzie inne,
 * a formatowanie kwoty do dziennika powtórzone trzy razy. Tu pracujesz.
 * Punkt wejścia: konstruktor {@code PaymentGateway(List<String> journal)} - nie zmieniaj.
 */
public class PaymentGateway {
    private final List<String> journal;

    public PaymentGateway(List<String> journal) {
        this.journal = journal;
    }

    public String authorize(String orderId, BigDecimal amount, String currency) {
        if (currency == null || currency.length() != 3) {
            throw new IllegalArgumentException("unknown currency " + currency);
        }
        journal.add("AUTH " + orderId + " " + amount.setScale(2, RoundingMode.HALF_UP) + " " + currency);
        return "AUTH-" + orderId;
    }

    public String charge(String orderId, BigDecimal amount, String currency) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (currency == null || currency.length() != 3) {
            throw new IllegalArgumentException("unknown currency " + currency);
        }
        journal.add("CHARGE " + orderId + " " + amount.setScale(2, RoundingMode.HALF_UP) + " " + currency);
        return "OK";
    }

    // bez sprawdzania: księgowość wysyła tędy także korekty z ujemną kwotą
    public String refund(String orderId, BigDecimal amount, String currency) {
        journal.add("REFUND " + orderId + " " + amount.setScale(2, RoundingMode.HALF_UP) + " " + currency);
        return "OK";
    }
}
