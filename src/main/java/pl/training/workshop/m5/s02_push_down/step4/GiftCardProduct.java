package pl.training.workshop.m5.s02_push_down.step4;

import java.math.BigDecimal;

/** Karta podarunkowa. Krok 2: nie dziedziczy już gwarancji, więc nie musi jej odrzucać. */
public class GiftCardProduct extends Product {
    public GiftCardProduct(String name, BigDecimal price) {
        super(name, price);
    }
}
