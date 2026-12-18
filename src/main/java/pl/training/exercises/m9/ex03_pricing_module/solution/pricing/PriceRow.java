package pl.training.exercises.m9.ex03_pricing_module.solution.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Wiersz tabeli cen - wnętrze modułu cen, niewidoczne dla katalogu i koszyka. */
class PriceRow {
    private final String sku;
    private BigDecimal price;
    private BigDecimal promoPrice;
    private LocalDate promoLastDay;

    PriceRow(String sku, BigDecimal price) {
        this.sku = sku;
        this.price = price;
    }

    String getSku() {
        return sku;
    }

    BigDecimal getPrice() {
        return price;
    }

    void setPrice(BigDecimal price) {
        this.price = price;
    }

    BigDecimal getPromoPrice() {
        return promoPrice;
    }

    void setPromoPrice(BigDecimal promoPrice) {
        this.promoPrice = promoPrice;
    }

    LocalDate getPromoLastDay() {
        return promoLastDay;
    }

    void setPromoLastDay(LocalDate promoLastDay) {
        this.promoLastDay = promoLastDay;
    }
}
