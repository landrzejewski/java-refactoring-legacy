package pl.training.workshop.m6.s13_one_many.step3;

import java.util.List;

import pl.training.workshop.m6.s13_one_many.Product;
import pl.training.workshop.m6.s13_one_many.Spec;

/**
 * Krok 3: została jedna metoda wyszukiwania. Klient, który ma kilka kryteriów, składa je w {@link AllOf}.
 *
 * <p>Sortowanie albo limit wyników dopisuje się teraz w jednym miejscu, a grupa specyfikacji może
 * zawierać inne grupy (np. zapisany filtr „tanie i dostępne” jako element większego filtra).
 */
class ProductCatalog {
    private final List<Product> products;

    ProductCatalog(List<Product> products) {
        this.products = List.copyOf(products);
    }

    List<Product> selectBy(Spec spec) {
        return products.stream().filter(spec::isSatisfiedBy).toList();
    }
}
