package pl.training.exercises.m6.ex16_bundle_composite;

import java.math.BigDecimal;

/** Pozycja koszyka - Komponent. Kontrakt ćwiczenia: nie zmieniaj. */
public interface CartItem {
    String sku();

    BigDecimal price();
}
