package pl.training.exercises.m6.ex09_category_composite.solution;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Kompozyt: kategoria z podkategoriami i produktami. Liczba produktów to suma po dzieciach.
 *
 * <p>Wariant bezpieczny: metody budujące są pakietowe i woła je tylko konwerter. Klient menu dostaje
 * gotowe drzewo i nie ma jak dodać węzła ani zrobić cyklu.
 */
final class Category implements CatalogNode {
    private final String name;
    private final Map<String, Category> subcategories = new TreeMap<>(); // kolejność menu: alfabetyczna
    private final List<ProductRef> products = new ArrayList<>();

    Category(String name) {
        this.name = name;
    }

    Category subcategory(String name) {
        return subcategories.computeIfAbsent(name, Category::new);
    }

    void add(ProductRef product) {
        products.add(product);
    }

    @Override
    public int productCount() {
        int count = products.stream().mapToInt(CatalogNode::productCount).sum();
        return count + subcategories.values().stream().mapToInt(CatalogNode::productCount).sum();
    }

    Optional<Category> find(List<String> path) {
        Category current = this;
        for (String segment : path) {
            current = current.subcategories.get(segment);
            if (current == null) {
                return Optional.empty();
            }
        }
        return Optional.of(current);
    }

    /** Zapisuje podkategorie (nie siebie) - korzeń drzewa nie jest pozycją menu. */
    void writeSubcategories(StringBuilder out, int depth) {
        for (Category category : subcategories.values()) {
            out.append("  ".repeat(depth)).append(category.name)
                    .append(" (").append(category.productCount()).append(")\n");
            category.writeSubcategories(out, depth + 1);
        }
    }
}
