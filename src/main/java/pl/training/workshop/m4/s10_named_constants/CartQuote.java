package pl.training.workshop.m4.s10_named_constants;

import java.math.BigDecimal;

/** Wycena koszyka i opis zastosowanego rabatu (pusty, gdy rabatu nie ma). Kontrakt - nie zmieniaj. */
public record CartQuote(BigDecimal total, String note) {
}
