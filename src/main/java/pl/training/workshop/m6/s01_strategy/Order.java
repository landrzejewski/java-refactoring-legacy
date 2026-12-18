package pl.training.workshop.m6.s01_strategy;

import java.math.BigDecimal;

/** Zamówienie widziane przez kasę: identyfikator i wartość towarów. Wspólne dla wszystkich wariantów sceny. */
public record Order(String id, BigDecimal total) {
}
