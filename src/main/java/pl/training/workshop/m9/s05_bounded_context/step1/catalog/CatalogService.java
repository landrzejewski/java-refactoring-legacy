package pl.training.workshop.m9.s05_bounded_context.step1.catalog;

import pl.training.workshop.m9.s05_bounded_context.step1.shared.Money;
import pl.training.workshop.m9.s05_bounded_context.step1.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.step1.shared.ProductRepository;

/** Katalog: formularz nowego produktu musi znać pola magazynu i księgowości, bo wszystkie są w {@code Product}. */
public class CatalogService {
    private final ProductRepository products;

    public CatalogService(ProductRepository products) {
        this.products = products;
    }

    public void register(String sku, String name, String category, Money listPrice,
                         int weightGrams, String location, String revenueAccount) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setCategory(category);
        product.setListPrice(listPrice);
        product.setWeightGrams(weightGrams);
        product.setLocation(location);
        product.setRevenueAccount(revenueAccount);
        products.save(product);
    }

    public String productPage(String sku) {
        Product product = products.find(sku);
        return product.getName() + " - " + product.getListPrice() + " zł";
    }
}
