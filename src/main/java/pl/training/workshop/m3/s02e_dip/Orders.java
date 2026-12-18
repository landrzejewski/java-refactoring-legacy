package pl.training.workshop.m3.s02e_dip;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: przyjęcie zamówienia z płatnością. Wynik: {@code "<id> PAID <transakcja>"} albo
 * {@code "<id> REJECTED <powód>"}; numery zamówień Z1, Z2, ... Nie zmieniaj.
 */
public interface Orders {
    String place(String customerId, BigDecimal amount);
}
