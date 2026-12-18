package pl.training.workshop.m2.s01_observable_behavior;

import java.math.BigDecimal;

/** Pozycja zamówienia: cena jednostkowa netto. Część kontraktu sceny - nie zmieniaj. */
public record OrderLine(String sku, int quantity, BigDecimal unitNet) {
}
