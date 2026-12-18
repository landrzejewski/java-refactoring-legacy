package pl.training.workshop.m6.s13_one_many.start;

import java.util.List;

import pl.training.workshop.m6.s13_one_many.Product;
import pl.training.workshop.m6.s13_one_many.Spec;

/**
 * Start: katalog ma osobną metodę dla jednej specyfikacji i osobną dla listy (slajd 6.13).
 *
 * <p>Obie wyrażają tę samą regułę wyszukiwania. Dodanie sortowania albo limitu wyników oznacza zmianę
 * w dwóch miejscach, a klient musi wybrać metodę w zależności od liczby kryteriów
 * (rozróżnienie „jeden lub wiele”, one/many distinction).
 */
class ProductCatalog {
    private final List<Product> products;

    ProductCatalog(List<Product> products) {
        this.products = List.copyOf(products);
    }

    List<Product> selectBy(Spec spec) {
        return products.stream().filter(spec::isSatisfiedBy).toList();
    }

    List<Product> selectBy(List<Spec> specs) {
        return products.stream()
                .filter(product -> specs.stream().allMatch(spec -> spec.isSatisfiedBy(product)))
                .toList();
    }
}
