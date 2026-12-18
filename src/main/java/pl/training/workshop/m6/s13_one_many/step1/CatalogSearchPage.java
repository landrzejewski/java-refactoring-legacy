package pl.training.workshop.m6.s13_one_many.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s13_one_many.ColorIs;
import pl.training.workshop.m6.s13_one_many.InStock;
import pl.training.workshop.m6.s13_one_many.PriceBelow;
import pl.training.workshop.m6.s13_one_many.Product;
import pl.training.workshop.m6.s13_one_many.ProductSearch;
import pl.training.workshop.m6.s13_one_many.SearchCriteria;
import pl.training.workshop.m6.s13_one_many.Spec;

/**
 * Klient katalogu. Wyszukiwarka zbiera kryteria w listę i woła metodę listową, a moduł promocji
 * woła metodę dla jednej specyfikacji.
 */
public class CatalogSearchPage implements ProductSearch {
    private final ProductCatalog catalog;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CatalogSearchPage(List<Product> products) {
        this.catalog = new ProductCatalog(products);
    }

    @Override
    public List<Product> search(SearchCriteria criteria) {
        List<Spec> specs = new ArrayList<>();
        if (criteria.color() != null) {
            specs.add(new ColorIs(criteria.color()));
        }
        if (criteria.maxPrice() != null) {
            specs.add(new PriceBelow(criteria.maxPrice()));
        }
        if (criteria.onlyAvailable()) {
            specs.add(new InStock());
        }
        return catalog.selectBy(specs);
    }

    @Override
    public List<Product> promotion(Spec spec) {
        return catalog.selectBy(spec);
    }
}
