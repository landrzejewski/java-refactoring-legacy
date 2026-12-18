package pl.training.exercises.m6.ex09_category_composite.solution;

import java.util.Arrays;
import java.util.List;

import pl.training.exercises.m6.ex09_category_composite.CatalogEntry;

/**
 * Konwerter starej postaci (ścieżki w napisach) na Kompozyt (slajd 6.9).
 *
 * <p>Dla danych, których nie da się wiernie odwzorować (pusty segment ścieżki), zgłasza błąd zamiast je
 * pomijać. Uwaga: zwykłe {@code "a/b/".split("/")} po cichu gubi końcowy pusty segment - dlatego
 * {@code split("/", -1)}, które zostawia puste segmenty na swoim miejscu.
 */
final class CategoryPathConverter {
    private CategoryPathConverter() {
    }

    static Category toTree(List<CatalogEntry> entries) {
        Category root = new Category("");
        for (CatalogEntry entry : entries) {
            String path = entry.categoryPath() == null ? "Uncategorized" : entry.categoryPath();
            List<String> segments = segments(path);
            if (segments.contains("")) {
                throw new IllegalArgumentException(
                        "empty segment in category path '" + path + "' (SKU " + entry.sku() + ")");
            }
            Category category = root;
            for (String segment : segments) {
                category = category.subcategory(segment);
            }
            category.add(new ProductRef(entry.sku()));
        }
        return root;
    }

    /** Segmenty ścieżki razem z pustymi ({@code "a//b"} -> {@code [a, "", b]}). */
    static List<String> segments(String path) {
        return Arrays.asList(path.split("/", -1));
    }
}
