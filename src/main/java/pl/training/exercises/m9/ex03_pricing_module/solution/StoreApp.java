package pl.training.exercises.m9.ex03_pricing_module.solution;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.Storefront;
import pl.training.exercises.m9.ex03_pricing_module.solution.cart.Cart;
import pl.training.exercises.m9.ex03_pricing_module.solution.catalog.Catalog;
import pl.training.exercises.m9.ex03_pricing_module.solution.pricing.Pricing;

/**
 * Składanie aplikacji z trzech modułów. Aplikacja widzi tylko ich wejścia: {@link Pricing}, {@link Catalog},
 * {@link Cart}. Repozytoriów i wierszy tabel nie da się stąd nawet utworzyć.
 */
public final class StoreApp implements Storefront {
    private final Pricing pricing = new Pricing();
    private final Catalog catalog = new Catalog(pricing);
    private final Cart cart = new Cart(pricing);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public StoreApp() {
    }

    @Override
    public void addProduct(String sku, String name) {
        catalog.addProduct(sku, name);
    }

    @Override
    public void changePrice(String sku, BigDecimal price) {
        pricing.changePrice(sku, price);
    }

    @Override
    public void startPromotion(String sku, BigDecimal promoPrice, LocalDate lastDay) {
        pricing.startPromotion(sku, promoPrice, lastDay);
    }

    @Override
    public String productPage(String sku, LocalDate today) {
        return catalog.productPage(sku, today);
    }

    @Override
    public BigDecimal cartLine(String sku, int quantity, LocalDate today) {
        return cart.linePrice(sku, quantity, today);
    }
}
