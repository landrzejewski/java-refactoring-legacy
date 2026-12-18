package pl.training.workshop.m6.s06_decorator.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s06_decorator.Product;

/**
 * Komponent konkretny (Concrete Component): pozycja koszyka bez dodatków. Krok 4: ostatnia flaga przeniesiona
 * do {@link GiftWrapped}. Nowy dodatek to nowy dekorator, a ta klasa się nie zmienia.
 */
public class LineItem implements Item {
    private final Product product;

    public LineItem(Product product) {
        this.product = product;
    }

    @Override
    public String sku() {
        return product.sku();
    }

    @Override
    public boolean requiresWrapping() {
        return false;
    }

    @Override
    public BigDecimal price() {
        return product.price();
    }

    @Override
    public String description() {
        return product.name();
    }
}
