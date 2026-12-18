package pl.training.workshop.m7.s09_double_negative.step2;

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

    /** Krok 1: nazwa twierdząca, na razie zdefiniowana przez starą metodę - jedna definicja reguły. */
    public boolean isExpired(LocalDate day) {
        return !isNotExpired(day);
    }
}
