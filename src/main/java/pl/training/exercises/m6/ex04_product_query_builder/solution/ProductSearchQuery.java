package pl.training.exercises.m6.ex04_product_query_builder.solution;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Zapytanie do wyszukiwarki produktów z budowniczym Blocha. Klient ustawia tylko to, czego potrzebuje,
 * nazwanymi metodami, a wartości domyślne są w jednym miejscu: w polach budowniczego.
 */
public final class ProductSearchQuery {
    private final String text;
    private final String category;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final List<String> brands;
    private final boolean inStockOnly;
    private final int page;
    private final int size;
    private final String sort;

    private ProductSearchQuery(Builder builder) {
        // reguła dotyczy dwóch pól, więc sprawdzamy ją na końcu budowy, gdy znane są oba
        if (builder.minPrice != null && builder.maxPrice != null && builder.minPrice.compareTo(builder.maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice > maxPrice");
        }
        this.text = builder.text;
        this.category = builder.category;
        this.minPrice = builder.minPrice;
        this.maxPrice = builder.maxPrice;
        this.brands = List.copyOf(builder.brands);   // kopia: kolejne wywołania budowniczego nie zmienią produktu
        this.inStockOnly = builder.inStockOnly;
        this.page = builder.page;
        this.size = builder.size;
        this.sort = builder.sort;
    }

    public static Builder builder() {
        return new Builder();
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

    /** Budowniczy Blocha. Wartości domyślne takie jak w starym konstruktorze dla {@code null}. */
    public static final class Builder {
        private String text;
        private String category;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private final List<String> brands = new ArrayList<>();
        private boolean inStockOnly;
        private int page = 0;
        private int size = 20;
        private String sort = "relevance";

        private Builder() {
        }

        public Builder text(String text) {
            this.text = text;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder minPrice(BigDecimal minPrice) {
            this.minPrice = minPrice;
            return this;
        }

        public Builder maxPrice(BigDecimal maxPrice) {
            this.maxPrice = maxPrice;
            return this;
        }

        public Builder brand(String brand) {
            brands.add(brand);
            return this;
        }

        public Builder inStockOnly() {
            this.inStockOnly = true;
            return this;
        }

        public Builder page(int page) {
            this.page = page;
            return this;
        }

        public Builder size(int size) {
            this.size = size;
            return this;
        }

        public Builder sort(String sort) {
            this.sort = sort;
            return this;
        }

        public ProductSearchQuery build() {
            return new ProductSearchQuery(this);
        }
    }
}
