package pl.training.exercises.m9.ex03_pricing_module.solution.cart;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.solution.pricing.PriceQuote;
import pl.training.exercises.m9.ex03_pricing_module.solution.pricing.Pricing;

/** Wejście modułu koszyka. Cenę obowiązującą danego dnia podaje moduł cen. */
public class Cart {
    private final Pricing pricing;

    public Cart(Pricing pricing) {
        this.pricing = pricing;
    }

    public BigDecimal linePrice(String sku, int quantity, LocalDate today) {
        PriceQuote quote = pricing.quoteFor(sku, today)
                .orElseThrow(() -> new IllegalStateException("no price for " + sku));
        return quote.unitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
