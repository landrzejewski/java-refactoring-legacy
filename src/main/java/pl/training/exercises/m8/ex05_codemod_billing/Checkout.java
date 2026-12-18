package pl.training.exercises.m8.ex05_codemod_billing;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia. Nie zmieniaj. Punkt wejścia: {@code ShopBilling.create(Billing, Loyalty, Clock)}. */
public interface Checkout {
    /** Zakup: pobranie środków i punkty lojalnościowe. */
    void buy(String account, BigDecimal amount);

    /** Rezerwacja: tylko autoryzacja kwoty, bez pobrania. */
    void reserve(String account, BigDecimal amount);

    /** Odnowienie abonamentu. */
    void renew(String account, BigDecimal amount);

    /** Czy dziś obowiązuje promocja (cennik). */
    boolean promoToday();
}
