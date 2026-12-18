package pl.training.exercises.m6.ex09_category_composite.start;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import pl.training.exercises.m6.ex09_category_composite.CatalogEntry;
import pl.training.exercises.m6.ex09_category_composite.CategoryMenu;

/**
 * Start: drzewo kategorii ukryte w napisach ścieżek.
 *
 * <p>Każda operacja odtwarza strukturę z tekstu na nowo: liczenie produktów porównuje prefiksy,
 * a menu wylicza głębokość, licząc ukośniki. Kategorie powstają tylko jako fragmenty napisów.
 */
public class CatalogCategories implements CategoryMenu {
    private final List<String> paths = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CatalogCategories(List<CatalogEntry> entries) {
        for (CatalogEntry entry : entries) {
            String path = entry.categoryPath() == null ? "Uncategorized" : entry.categoryPath();
            if (path.isEmpty() || path.startsWith("/") || path.endsWith("/") || path.contains("//")) {
                throw new IllegalArgumentException(
                        "empty segment in category path '" + path + "' (SKU " + entry.sku() + ")");
            }
            paths.add(path);
        }
    }

    @Override
    public int productCount(String path) {
        int count = 0;
        for (String p : paths) {
            if (p.equals(path) || p.startsWith(path + "/")) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String render() {
        TreeSet<String> categories = new TreeSet<>();
        for (String p : paths) {
            for (int i = 0; i < p.length(); i++) {
                if (p.charAt(i) == '/') {
                    categories.add(p.substring(0, i));
                }
            }
            categories.add(p);
        }
        String menu = "";
        for (String category : categories) {
            int depth = (int) category.chars().filter(c -> c == '/').count();
            String name = category.substring(category.lastIndexOf('/') + 1);
            menu += "  ".repeat(depth) + name + " (" + productCount(category) + ")\n";
        }
        return menu;
    }
}
