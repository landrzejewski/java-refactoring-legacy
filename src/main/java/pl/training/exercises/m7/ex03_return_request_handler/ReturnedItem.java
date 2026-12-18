package pl.training.exercises.m7.ex03_return_request_handler;

import java.math.BigDecimal;

/** Zwracana pozycja: cena zapłacona za sztukę i czy opakowanie otwarto. Nie zmieniaj. */
public record ReturnedItem(String sku, int quantity, BigDecimal paidUnitPrice, boolean opened) {
}
