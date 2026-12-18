package pl.training.workshop.m4.s04_rename;

import java.math.BigDecimal;

/** Zamówienie, za które klient dostaje punkty. Kontrakt sceny - nie zmieniaj. */
public record Order(String customerId, String customerName, BigDecimal total) {
}
