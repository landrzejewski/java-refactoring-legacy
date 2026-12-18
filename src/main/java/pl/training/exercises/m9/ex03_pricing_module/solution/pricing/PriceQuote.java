package pl.training.exercises.m9.ex03_pricing_module.solution.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model opublikowany modułu cen: cena obowiązująca danego dnia. {@code promotionLastDay} jest {@code null},
 * gdy obowiązuje cena regularna. Klienci nie wiedzą, jak ceny i promocje są przechowywane.
 */
public record PriceQuote(String sku, BigDecimal unitPrice, LocalDate promotionLastDay) {
    public boolean promotional() {
        return promotionLastDay != null;
    }
}
