package pl.training.exercises.m9.ex03_pricing_module.start.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Wiersz tabeli cen: cena regularna i opcjonalna promocja (cena i ostatni dzień). */
public class PriceRow {
    private final String sku;
    private BigDecimal price;
    private BigDecimal promoPrice;
    private LocalDate promoLastDay;

    public PriceRow(String sku, BigDecimal price) {
        this.sku = sku;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPromoPrice() {
        return promoPrice;
    }

    public void setPromoPrice(BigDecimal promoPrice) {
        this.promoPrice = promoPrice;
    }

    public LocalDate getPromoLastDay() {
        return promoLastDay;
    }

    public void setPromoLastDay(LocalDate promoLastDay) {
        this.promoLastDay = promoLastDay;
    }
}
