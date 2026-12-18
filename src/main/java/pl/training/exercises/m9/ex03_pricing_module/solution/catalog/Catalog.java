package pl.training.exercises.m9.ex03_pricing_module.solution.catalog;

import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.solution.pricing.PriceQuote;
import pl.training.exercises.m9.ex03_pricing_module.solution.pricing.Pricing;

/** Wejście modułu katalogu: produkty i ich strona. O cenę pyta moduł cen - nie zna tabeli cen ani reguły promocji. */
public class Catalog {
    private final ProductRepository productRepository = new ProductRepository();
    private final Pricing pricing;

    public Catalog(Pricing pricing) {
        this.pricing = pricing;
    }

    public void addProduct(String sku, String name) {
        productRepository.save(new Product(sku, name));
    }

    public String productPage(String sku, LocalDate today) {
        Product product = productRepository.find(sku);
        return pricing.quoteFor(sku, today)
                .map(quote -> product.getName() + " | " + describe(quote))
                .orElse(product.getName() + " | cena niedostępna");
    }

    private static String describe(PriceQuote quote) {
        if (quote.promotional()) {
            return quote.unitPrice() + " zł (promocja do " + quote.promotionLastDay() + ")";
        }
        return quote.unitPrice() + " zł";
    }
}
