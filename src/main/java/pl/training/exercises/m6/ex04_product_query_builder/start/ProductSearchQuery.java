package pl.training.exercises.m6.ex04_product_query_builder.start;

import java.math.BigDecimal;
import java.util.List;

/**
 * Zapytanie do wyszukiwarki produktów: dziewięć parametrów, z których prawie wszystkie są opcjonalne.
 * {@code null} oznacza „nie podano”: dla strony, rozmiaru strony i sortowania obowiązują wartości domyślne.
 * Tu pracujesz.
 */
public class ProductSearchQuery {
    private final String text;
    private final String category;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final List<String> brands;
    private final boolean inStockOnly;
    private final int page;
    private final int size;
    private final String sort;

    public ProductSearchQuery(String text, String category, BigDecimal minPrice, BigDecimal maxPrice,
                              List<String> brands, Boolean inStockOnly, Integer page, Integer size, String sort) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice > maxPrice");
        }
        this.text = text;
        this.category = category;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.brands = brands == null ? List.of() : brands;
        this.inStockOnly = inStockOnly != null && inStockOnly;
        this.page = page == null ? 0 : page;
        this.size = size == null ? 20 : size;
        this.sort = sort == null ? "relevance" : sort;
    }

    public String toQueryString() {
        StringBuilder query = new StringBuilder();
        append(query, "text", text);
        append(query, "category", category);
        append(query, "minPrice", minPrice == null ? null : minPrice.toPlainString());
        append(query, "maxPrice", maxPrice == null ? null : maxPrice.toPlainString());
        append(query, "brand", brands.isEmpty() ? null : String.join(",", brands));
        append(query, "inStock", inStockOnly ? "true" : null);
        append(query, "page", String.valueOf(page));
        append(query, "size", String.valueOf(size));
        append(query, "sort", sort);
        return query.toString();
    }

    private static void append(StringBuilder query, String name, String value) {
        if (value != null) {
            query.append(query.isEmpty() ? "" : "&").append(name).append('=').append(value);
        }
    }
}
