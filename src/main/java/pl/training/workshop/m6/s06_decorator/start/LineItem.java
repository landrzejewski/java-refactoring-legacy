package pl.training.workshop.m6.s06_decorator.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m6.s06_decorator.Product;

/**
 * Start: pozycja koszyka z trzema dodatkami zapisanymi flagami (slajd 6.6). Te same warunki powtarzają się
 * w {@link #price()} i {@link #description()}, a każdy nowy dodatek to kolejne pole i kolejne warunki.
 * Podklasa na każdą kombinację dodatków to 2³ = 8 klas.
 */
public class LineItem {
    private static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("9.99");
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.02");
    private static final BigDecimal EXPRESS_FEE = new BigDecimal("15.00");

    private final Product product;
    private final boolean giftWrap;
    private final boolean insured;
    private final boolean express;

    public LineItem(Product product, boolean giftWrap, boolean insured, boolean express) {
        this.product = product;
        this.giftWrap = giftWrap;
        this.insured = insured;
        this.express = express;
    }

    public String sku() {
        return product.sku();
    }

    public boolean isGiftWrap() {
        return giftWrap;
    }

    public BigDecimal price() {
        BigDecimal price = product.price();
        if (giftWrap) {
            price = price.add(GIFT_WRAP_FEE);
        }
        if (insured) {
            // ubezpieczenie od ceny, która zawiera już pakowanie
            price = price.add(price.multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP));
        }
        if (express) {
            price = price.add(EXPRESS_FEE);
        }
        return price;
    }

    public String description() {
        return product.name()
                + (giftWrap ? " + pakowanie" : "")
                + (insured ? " + ubezpieczenie" : "")
                + (express ? " + ekspres" : "");
    }
}
