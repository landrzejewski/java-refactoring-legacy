package pl.training.workshop.m7.s09_double_negative.start;

import java.time.LocalDate;

/** Kupon rabatowy. Ważny do końca dnia {@code validUntil} włącznie. */
public class Coupon {
    private final String code;
    private final LocalDate validUntil;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Coupon(String code, LocalDate validUntil) {
        this.code = code;
        this.validUntil = validUntil;
    }

    public String code() {
        return code;
    }

    /** Nazwa przecząca: wywołujący piszą {@code !coupon.isNotExpired(today)}, czyli podwójne zaprzeczenie. */
    public boolean isNotExpired(LocalDate day) {
        return !day.isAfter(validUntil);
    }
}
