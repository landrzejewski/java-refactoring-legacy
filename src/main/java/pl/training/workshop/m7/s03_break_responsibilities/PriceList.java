package pl.training.workshop.m7.s03_break_responsibilities;

import java.math.BigDecimal;

/** Cennik działu finansów. Dla nieznanego SKU rzuca {@code IllegalArgumentException}. Nie zmieniaj. */
public interface PriceList {
    BigDecimal priceOf(String sku);
}
