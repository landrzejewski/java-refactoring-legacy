package pl.training.exercises.m6.ex01_promotion_strategy;

import java.math.BigDecimal;

/** Zamówienie widziane przez promocje: wartość koszyka i liczba wcześniejszych zamówień klienta. Nie zmieniaj. */
public record Order(String id, BigDecimal total, int previousOrders) {
}
