package pl.training.exercises.m9.ex03_pricing_module.solution.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Jedyne wejście modułu cen. Udostępnia operacje dziedzinowe (zmień cenę, uruchom promocję, podaj cenę
 * obowiązującą danego dnia), a nie {@code find/save} na tabeli cen. Reguła „promocja obowiązuje do ostatniego
 * dnia włącznie” jest tu jedyny raz - wcześniej powtarzały ją katalog i koszyk.
 */
public class Pricing {
    private final PriceRepository priceRepository = new PriceRepository();

    public void changePrice(String sku, BigDecimal price) {
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            priceRepository.save(new PriceRow(sku, price));
        } else {
            row.setPrice(price);
            priceRepository.save(row);
        }
    }

    public void startPromotion(String sku, BigDecimal promoPrice, LocalDate lastDay) {
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            throw new IllegalStateException("no price for " + sku);
        }
        row.setPromoPrice(promoPrice);
        row.setPromoLastDay(lastDay);
        priceRepository.save(row);
    }

    /** Cena obowiązująca w dniu {@code day}; pusta, gdy produkt nie ma ceny. */
    public Optional<PriceQuote> quoteFor(String sku, LocalDate day) {
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            return Optional.empty();
        }
        if (row.getPromoPrice() != null && !day.isAfter(row.getPromoLastDay())) {
            return Optional.of(new PriceQuote(sku, row.getPromoPrice(), row.getPromoLastDay()));
        }
        return Optional.of(new PriceQuote(sku, row.getPrice(), null));
    }
}
