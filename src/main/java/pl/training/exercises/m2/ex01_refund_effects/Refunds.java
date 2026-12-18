package pl.training.exercises.m2.ex01_refund_effects;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface Refunds {
    /** Oddaje klientowi pieniądze za zgłoszenie i zwraca oddaną kwotę. */
    BigDecimal refund(String returnId);
}
