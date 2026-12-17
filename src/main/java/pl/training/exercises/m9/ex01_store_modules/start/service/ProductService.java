package pl.training.exercises.m9.ex01_store_modules.start.service;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex01_store_modules.start.model.Product;
import pl.training.exercises.m9.ex01_store_modules.start.repository.ProductRepository;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void addProduct(String sku, String name, BigDecimal price, int stock) {
        productRepository.save(new Product(sku, name, price, stock));
    }

    public int getStock(String sku) {
        Product product = productRepository.findBySku(sku);
        return product == null ? 0 : product.getStock();
    }
}
