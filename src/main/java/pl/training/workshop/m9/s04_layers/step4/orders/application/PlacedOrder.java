package pl.training.workshop.m9.s04_layers.step4.orders.application;

import java.math.BigDecimal;

/** Wynik przypadku użycia dla kanału: numer i wartość zamówienia. */
public record PlacedOrder(String id, BigDecimal total) {
}
