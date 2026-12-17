package pl.training.exercises.m6.ex01_shipping.solution;

import java.math.BigDecimal;

/** Strategia: cennik przewoźnika (cena za samą wysyłkę, bez pobrania). */
@FunctionalInterface
interface Tariff {

    BigDecimal priceFor(int grams);
}
