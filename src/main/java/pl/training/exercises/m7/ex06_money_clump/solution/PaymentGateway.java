package pl.training.exercises.m7.ex06_money_clump.solution;

import java.util.List;

/**
 * Rozwiązanie: każda operacja przyjmuje {@link Money}. Stare sygnatury {@code (orderId, amount, currency)}
 * przeszły okres przejściowy ({@code @Deprecated}, delegacja) i zostały usunięte po przełączeniu
 * {@link CheckoutPayments}. Reguły sprawdzania zostały w metodach, bo są różne - patrz Javadoc {@link Money}.
 */
public class PaymentGateway {
    private final List<String> journal;

    public PaymentGateway(List<String> journal) {
        this.journal = journal;
    }

    public String authorize(String orderId, Money money) {
        if (!money.hasKnownCurrency()) {
            throw new IllegalArgumentException("unknown currency " + money.currency());
        }
        journal.add("AUTH " + orderId + " " + money.formatted());
        return "AUTH-" + orderId;
    }

    public String charge(String orderId, Money money) {
        if (money.amount().signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (!money.hasKnownCurrency()) {
            throw new IllegalArgumentException("unknown currency " + money.currency());
        }
        journal.add("CHARGE " + orderId + " " + money.formatted());
        return "OK";
    }

    // bez sprawdzania: księgowość wysyła tędy także korekty z ujemną kwotą
    public String refund(String orderId, Money money) {
        journal.add("REFUND " + orderId + " " + money.formatted());
        return "OK";
    }
}
