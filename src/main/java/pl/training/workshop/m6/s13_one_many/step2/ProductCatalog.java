package pl.training.workshop.m6.s13_one_many.step2;

import java.util.List;

import pl.training.workshop.m6.s13_one_many.Product;
import pl.training.workshop.m6.s13_one_many.Spec;

/**
 * Krok 2: metoda listowa tworzy kompozyt i woła metodę dla jednej specyfikacji.
 *
 * <p>Reguła wyszukiwania (filtrowanie, kolejność katalogu) jest już tylko w jednym miejscu. Metoda listowa
 * zostaje na razie jako cienka nakładka, bo korzysta z niej wyszukiwarka.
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
        return selectBy(new AllOf(specs));
    }
}
