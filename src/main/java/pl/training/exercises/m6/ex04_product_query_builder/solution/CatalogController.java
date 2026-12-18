package pl.training.exercises.m6.ex04_product_query_builder.solution;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m6.ex04_product_query_builder.CatalogQueries;

/** Klient zapytania: każde wywołanie mówi, które parametry ustawia. */
public class CatalogController implements CatalogQueries {

    public CatalogController() {
    }

    @Override
    public String quickSearch(String text) {
        return ProductSearchQuery.builder().text(text).build().toQueryString();
    }

    @Override
    public String categoryPage(String category, int page) {
        return ProductSearchQuery.builder()
                .category(category)
                .inStockOnly()
                .page(page)
                .size(48)
                .sort("price_asc")
                .build()
                .toQueryString();
    }

    @Override
    public String priceRange(String category, BigDecimal minPrice, BigDecimal maxPrice) {
        return ProductSearchQuery.builder()
                .category(category)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .sort("price_asc")
                .build()
                .toQueryString();
    }

    @Override
    public List<String> brandFacets(String text, List<String> brands) {
        List<ProductSearchQuery> queries = new ArrayList<>();
        ProductSearchQuery.Builder builder = ProductSearchQuery.builder().text(text);
        for (String brand : brands) {
            queries.add(builder.brand(brand).build());
        }
        return queries.stream().map(ProductSearchQuery::toQueryString).toList();
    }
}
