package pl.training.exercises.m6.ex05_discount_factory;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: ceny w koszyku i w ofercie. Nie zmieniaj. */
public interface Pricing {
    /**
     * Kwota do zapłaty za koszyk: najpierw kupon (może go nie być: {@code null}), potem rabat stałego klienta.
     */
    BigDecimal cartTotal(Customer customer, BigDecimal amount, String coupon);

    /** Notka z ceną w ofercie wysyłanej klientowi, np. {@code Cena: 192.00 (stały klient -4%)}. */
    String offerNote(Customer customer, BigDecimal amount);
}
