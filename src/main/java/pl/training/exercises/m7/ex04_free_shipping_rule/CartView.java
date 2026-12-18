package pl.training.exercises.m7.ex04_free_shipping_rule;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Podgląd koszyka widziany przez testy. Kontrakt ćwiczenia - nie zmieniaj. */
public interface CartView {
    /** Koszt dostawy dla wartości towaru (skala 2). */
    BigDecimal shippingCost(BigDecimal goodsValue);

    /** Ostatni dzień na odstąpienie od umowy dla towaru doręczonego w podanym dniu. */
    LocalDate returnDeadline(LocalDate deliveredOn);
}
