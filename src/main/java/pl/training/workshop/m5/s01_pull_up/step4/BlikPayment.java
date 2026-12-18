package pl.training.workshop.m5.s01_pull_up.step4;

import java.math.BigDecimal;
import java.time.Clock;

/** Płatność BLIK. Nie ma pola {@code reference}. */
public class BlikPayment extends Payment {
    private static int sequence; // własny licznik tej podklasy - nie przenosić w górę

    private final String number;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BlikPayment(BigDecimal amount, Clock clock) {
        super(amount, clock);
        this.number = "BLIK/" + (++sequence);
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
    protected String method() {
        return "BLIK";
    }
}
