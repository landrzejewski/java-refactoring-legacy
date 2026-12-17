package pl.training.exercises.m3.ex03_shop_checkout.solution.app;

import java.util.Optional;

import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Product;

/** Port: skąd przypadek użycia bierze produkty. */
public interface ProductCatalog {

    Optional<Product> find(String sku);
}
