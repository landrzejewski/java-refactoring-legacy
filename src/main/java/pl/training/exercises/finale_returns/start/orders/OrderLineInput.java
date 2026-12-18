package pl.training.exercises.finale_returns.start.orders;

import java.math.BigDecimal;

/** Pozycja składanego zamówienia: cena jednostkowa to cena zapłacona, już po rabatach. */
public record OrderLineInput(String sku, int quantity, BigDecimal unitPrice) {
}
