package pl.training.workshop.m5.s06_extractinterface.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s06: Extract Interface z perspektywy klienta.
 *
 * Rola "pozycja z ceną brutto i stawką VAT", wydzielona z tego, czego używa {@link Cart}. Nie ma tu
 * {@code title()}, {@code seat()} ani {@code name()}, bo koszyka nie obchodzą. Interfejs to rola
 * jednej grupy klientów, a nie kopia całego publicznego API klasy.
 */
public interface Priceable {
    Money price();

    int vatPercent();
}
