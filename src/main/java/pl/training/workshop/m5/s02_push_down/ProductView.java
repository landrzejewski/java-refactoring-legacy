package pl.training.workshop.m5.s02_push_down;

import java.math.BigDecimal;

/** Kontrakt sceny: produkt widziany przez testy. Implementuje go klasa bazowa {@code Product}. Nie zmieniaj go. */
public interface ProductView {
    String name();

    BigDecimal price();
}
