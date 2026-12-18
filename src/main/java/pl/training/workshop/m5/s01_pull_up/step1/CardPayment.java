package pl.training.workshop.m5.s01_pull_up.step1;

import java.math.BigDecimal;
import java.time.Clock;

import pl.training.workshop.m5.s01_pull_up.Referenced;

/** Płatność kartą. */
public class CardPayment extends Payment implements Referenced {
    private static int sequence;

    private final String number;
    private final BigDecimal amount;
    private final String reference; // numer transakcji u operatora kart, potrzebny do zwrotu

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CardPayment(String reference, BigDecimal amount, Clock clock) {
        this.number = "KARTA/" + (++sequence);
        this.reference = reference;
        this.amount = amount;
        this.createdAt = clock.instant();
    }

    /** Tylko dla testów: zeruje numerację płatności kartą. */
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
    public String reference() {
        return reference;
    }

    @Override
    public String describe() {
        return method() + ": " + amount;
    }

    private String method() {
        return "karta";
    }
}
