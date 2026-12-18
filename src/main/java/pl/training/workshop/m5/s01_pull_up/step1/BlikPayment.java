package pl.training.workshop.m5.s01_pull_up.step1;

import java.math.BigDecimal;
import java.time.Clock;

/** Płatność BLIK. Nie ma pola {@code reference}. */
public class BlikPayment extends Payment {
    private static int sequence;

    private final String number;
    private final BigDecimal amount;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BlikPayment(BigDecimal amount, Clock clock) {
        this.number = "BLIK/" + (++sequence);
        this.amount = amount;
        this.createdAt = clock.instant();
    }

    /** Tylko dla testów: zeruje numerację płatności BLIK. */
    public static void resetSequence() {
        sequence = 0;
    }

    @Override
    public String number() {
        return number;
    }

    @Override
    public BigDecimal total() {
        return amount;
    }

    @Override
    public String describe() {
        return method() + ": " + amount;
    }

    private String method() {
        return "BLIK";
    }
}
