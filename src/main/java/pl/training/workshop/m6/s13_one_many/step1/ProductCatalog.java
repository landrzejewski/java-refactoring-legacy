package pl.training.workshop.m6.s13_one_many.step1;

import java.util.List;

import pl.training.workshop.m6.s13_one_many.Product;
import pl.training.workshop.m6.s13_one_many.Spec;

/**
 * Krok 1: katalog jeszcze bez zmian. Obok powstał kompozyt {@link AllOf} - najmniejszy element wzorca,
 * którego nikt jeszcze nie używa, więc zachowanie na pewno się nie zmieniło.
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
