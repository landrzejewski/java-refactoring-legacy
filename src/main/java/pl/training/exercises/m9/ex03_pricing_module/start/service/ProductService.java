package pl.training.exercises.m9.ex03_pricing_module.start.service;

import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.start.model.PriceRow;
import pl.training.exercises.m9.ex03_pricing_module.start.model.Product;
import pl.training.exercises.m9.ex03_pricing_module.start.repository.PriceRepository;
import pl.training.exercises.m9.ex03_pricing_module.start.repository.ProductRepository;

/** Katalog: strona produktu. Czyta tabelę cen wprost i sam rozstrzyga, czy promocja obowiązuje. */
public class ProductService {
    private final ProductRepository productRepository;
    private final PriceRepository priceRepository;

    public ProductService(ProductRepository productRepository, PriceRepository priceRepository) {
        this.productRepository = productRepository;
        this.priceRepository = priceRepository;
    }

    public void addProduct(String sku, String name) {
        productRepository.save(new Product(sku, name));
    }

    public String productPage(String sku, LocalDate today) {
        Product product = productRepository.find(sku);
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            return product.getName() + " | cena niedostępna";
        }
        if (row.getPromoPrice() != null && !today.isAfter(row.getPromoLastDay())) {
            return product.getName() + " | " + row.getPromoPrice() + " zł (promocja do " + row.getPromoLastDay() + ")";
        }
        return product.getName() + " | " + row.getPrice() + " zł";
    }
}
