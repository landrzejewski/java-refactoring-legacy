package pl.training.exercises.m6.ex04_product_query_builder.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m6.ex04_product_query_builder.CatalogQueries;

/**
 * Klient zapytania: z wywołań konstruktora nie da się odczytać, który {@code null} jest którym parametrem.
 * Nie zmieniaj tylko sygnatury konstruktora - używają go testy.
 */
public class CatalogController implements CatalogQueries {

    public CatalogController() {
    }

    @Override
    public String quickSearch(String text) {
        return new ProductSearchQuery(text, null, null, null, null, null, null, null, null).toQueryString();
    }

    @Override
    public String categoryPage(String category, int page) {
        return new ProductSearchQuery(null, category, null, null, null, true, page, 48, "price_asc").toQueryString();
    }

    @Override
    public String priceRange(String category, BigDecimal minPrice, BigDecimal maxPrice) {
        return new ProductSearchQuery(null, category, minPrice, maxPrice, null, null, null, null, "price_asc")
                .toQueryString();
    }

    @Override
    public List<String> brandFacets(String text, List<String> brands) {
        List<ProductSearchQuery> queries = new ArrayList<>();
        List<String> selected = new ArrayList<>();
        for (String brand : brands) {
            selected.add(brand);
            queries.add(new ProductSearchQuery(text, null, null, null, new ArrayList<>(selected), null, null, null, null));
        }
        return queries.stream().map(ProductSearchQuery::toQueryString).toList();
    }
}
