package pl.training.workshop.m5.s01_pull_up.step2;

import java.math.BigDecimal;
import java.time.Clock;

import pl.training.workshop.m5.s01_pull_up.Referenced;

/** Przelew tradycyjny. */
public class TransferPayment extends Payment implements Referenced {
    private static int sequence;

    private final String number;
    private final String reference; // tytuł przelewu wpisany przez klienta, służy do dopasowania wpłaty

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public TransferPayment(String reference, BigDecimal amount, Clock clock) {
        super(amount);
        this.number = "PRZELEW/" + (++sequence);
        this.reference = reference;
        this.createdAt = clock.instant();
    }

    /** Tylko dla testów: zeruje numerację przelewów. */
    public static void resetSequence() {
        sequence = 0;
    }

    @Override
    public String number() {
        return number;
    }

    @Override
    public String reference() {
        return reference;
    }

    @Override
    public String describe() {
        return method() + ": " + total();
    }

    private String method() {
        return "przelew";
    }
}
