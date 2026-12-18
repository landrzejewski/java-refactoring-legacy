package pl.training.workshop.m6.s05_factory;

import java.math.BigDecimal;

/** Pozycja zamówienia. Kategoria {@code BOOK} ma obniżoną stawkę VAT. */
public record OrderLine(String sku, String category, int quantity, BigDecimal unitPrice) {
}
