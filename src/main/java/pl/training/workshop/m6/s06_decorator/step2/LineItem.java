package pl.training.workshop.m6.s06_decorator.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m6.s06_decorator.Product;

/**
 * Pozycja koszyka. Krok 2: dodatek „ekspres” przeniesiony do dekoratora {@link Express}. Zostały dwie flagi.
 */
public class LineItem implements Item {
    private static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("9.99");
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.02");

    private final Product product;
    private final boolean giftWrap;
    private final boolean insured;

    public LineItem(Product product, boolean giftWrap, boolean insured) {
        this.product = product;
        this.giftWrap = giftWrap;
        this.insured = insured;
    }

    @Override
    public String sku() {
        return product.sku();
    }

    @Override
    public boolean requiresWrapping() {
        return giftWrap;
    }

    @Override
    public BigDecimal price() {
        BigDecimal price = product.price();
        if (giftWrap) {
            price = price.add(GIFT_WRAP_FEE);
        }
        if (insured) {
            // ubezpieczenie od ceny, która zawiera już pakowanie
            price = price.add(price.multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP));
        }
        return price;
    }

    @Override
    public String description() {
        return product.name()
                + (giftWrap ? " + pakowanie" : "")
                + (insured ? " + ubezpieczenie" : "");
    }
}
