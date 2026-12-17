package pl.training.exercises.m6.ex01_shipping;

import java.math.BigDecimal;

/**
 * Wycena wysyłki - część kontraktu ćwiczenia.
 *
 * @param carrier      kod przewoźnika, taki jak w {@link Parcel#carrier()}
 * @param price        cena w złotych (z opłatą za pobranie)
 * @param deliveryDays liczba dni roboczych do doręczenia
 */
public record Quote(String carrier, BigDecimal price, int deliveryDays) {
}
