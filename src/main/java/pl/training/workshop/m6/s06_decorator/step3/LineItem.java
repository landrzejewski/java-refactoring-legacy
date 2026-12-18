package pl.training.workshop.m6.s06_decorator.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s06_decorator.Product;

/**
 * Pozycja koszyka. Krok 3: ubezpieczenie przeniesione do dekoratora {@link Insured}. Została jedna flaga.
 */
public class LineItem implements Item {
    private static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("9.99");

    private final Product product;
    private final boolean giftWrap;

    public LineItem(Product product, boolean giftWrap) {
        this.product = product;
        this.giftWrap = giftWrap;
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
        return price;
    }

    @Override
    public String description() {
        return product.name() + (giftWrap ? " + pakowanie" : "");
    }
}
