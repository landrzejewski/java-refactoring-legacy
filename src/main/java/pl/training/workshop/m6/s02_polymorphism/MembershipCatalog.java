package pl.training.workshop.m6.s02_polymorphism;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Kontrakt sceny: trzy reguły zależne od rodzaju członkostwa, liczone dla członkostwa odczytanego z wiersza
 * bazy (kolumny {@code customer_id}, {@code type}, {@code users}). Nie zmieniaj go.
 */
public interface MembershipCatalog {
    /** Miesięczna opłata abonamentowa. */
    BigDecimal monthlyFee(Map<String, Object> row);

    /** Wartość koszyka, od której dostawa jest darmowa. */
    BigDecimal freeShippingThreshold(Map<String, Object> row);

    /** Mnożnik punktów lojalnościowych. */
    int pointsMultiplier(Map<String, Object> row);
}
