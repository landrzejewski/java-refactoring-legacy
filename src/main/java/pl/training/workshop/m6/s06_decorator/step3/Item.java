package pl.training.workshop.m6.s06_decorator.step3;

import java.math.BigDecimal;

/**
 * Komponent (Component) wzorca Dekorator. Koszyk i stacja pakowania pracują na {@code Item} (od kroku 2), więc
 * interfejs dostaje też {@link #sku()} i {@link #requiresWrapping()}. Dekoratory tylko je przekazują dalej.
 *
 * <p>{@code requiresWrapping()} zastępuje pytanie o flagę albo o klasę obiektu: po opakowaniu
 * {@code instanceof} i {@code getClass()} widzą dekorator, a nie pozycję (slajd „Kolejność warstw, tożsamość…”).
 */
public interface Item {
    String sku();

    BigDecimal price();

    String description();

    boolean requiresWrapping();
}
