package pl.training.workshop.m7.s09_double_negative.step3;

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

    /**
     * Krok 3: reguła przeniesiona do nazwy twierdzącej, {@code isNotExpired} usunięte (Safe Delete).
     * Dokładne zaprzeczenie {@code !day.isAfter(validUntil)} to {@code day.isAfter(validUntil)} - kupon jest ważny
     * w ostatnim dniu. Zapis {@code !day.isBefore(validUntil)} przesunąłby granicę o jeden dzień.
     */
    public boolean isExpired(LocalDate day) {
        return day.isAfter(validUntil);
    }
}
