package pl.training.exercises.m9.ex03_pricing_module.start;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.Storefront;
import pl.training.exercises.m9.ex03_pricing_module.start.repository.PriceRepository;
import pl.training.exercises.m9.ex03_pricing_module.start.repository.ProductRepository;
import pl.training.exercises.m9.ex03_pricing_module.start.service.CartService;
import pl.training.exercises.m9.ex03_pricing_module.start.service.PriceAdminService;
import pl.training.exercises.m9.ex03_pricing_module.start.service.ProductService;

/** Składanie aplikacji. Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link Storefront}. */
public final class StoreApp implements Storefront {
    private final ProductService productService;
    private final CartService cartService;
    private final PriceAdminService priceAdminService;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public StoreApp() {
        ProductRepository productRepository = new ProductRepository();
        PriceRepository priceRepository = new PriceRepository();
        this.productService = new ProductService(productRepository, priceRepository);
        this.cartService = new CartService(priceRepository);
        this.priceAdminService = new PriceAdminService(priceRepository);
    }

    @Override
    public void addProduct(String sku, String name) {
        productService.addProduct(sku, name);
    }

    @Override
    public void changePrice(String sku, BigDecimal price) {
        priceAdminService.changePrice(sku, price);
    }

    @Override
    public void startPromotion(String sku, BigDecimal promoPrice, LocalDate lastDay) {
        priceAdminService.startPromotion(sku, promoPrice, lastDay);
    }

    @Override
    public String productPage(String sku, LocalDate today) {
        return productService.productPage(sku, today);
    }

    @Override
    public BigDecimal cartLine(String sku, int quantity, LocalDate today) {
        return cartService.linePrice(sku, quantity, today);
    }
}
