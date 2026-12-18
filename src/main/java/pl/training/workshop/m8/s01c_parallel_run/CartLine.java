package pl.training.workshop.m8.s01c_parallel_run;

import java.math.BigDecimal;

/** Pozycja koszyka. SKU zaczynające się od {@code GIFT-} to karty podarunkowe. */
public record CartLine(String sku, int quantity, BigDecimal unitPrice) {
}
