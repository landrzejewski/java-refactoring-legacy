package pl.training.workshop.m6.s06_decorator.step1;

import java.math.BigDecimal;

/**
 * Komponent (Component) wzorca Dekorator, wyodrębniony z {@link LineItem} (Extract Interface, punkt 5.5).
 * Krok 1: tylko metody, na które wpływają dodatki (slajd 6.6, mechanika, punkt 1).
 */
public interface Item {
    BigDecimal price();

    String description();
}
