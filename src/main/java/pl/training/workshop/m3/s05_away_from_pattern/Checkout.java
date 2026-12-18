package pl.training.workshop.m3.s05_away_from_pattern;

import java.math.BigDecimal;

/** Kontrakt sceny: {@code "<id> PAID <transakcja>"} albo {@code "<id> DECLINED <powód>"}. Nie zmieniaj. */
public interface Checkout {
    String pay(String orderId, BigDecimal amount);
}
