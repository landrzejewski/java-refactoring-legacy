package pl.training.exercises.m8.ex06_price_json;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: ceny produktów. Nie zmieniaj. Punkt wejścia: {@code ProductPrices.create(ProductTable)}. */
public interface Prices {
    void setPrice(String sku, BigDecimal price);

    BigDecimal price(String sku);
}
