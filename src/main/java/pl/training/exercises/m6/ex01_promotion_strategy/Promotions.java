package pl.training.exercises.m6.ex01_promotion_strategy;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface Promotions {
    /**
     * Rabat za kod kampanii wpisany przez klienta w koszyku. Brak kodu ({@code null} albo pusty napis)
     * oznacza brak rabatu.
     */
    BigDecimal discount(Order order, String campaignCode);

    /** Kwota do zapłaty po rabacie. */
    BigDecimal amountDue(Order order, String campaignCode);
}
