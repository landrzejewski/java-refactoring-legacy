package pl.training.exercises.m6.ex09_category_composite.solution;

import java.util.List;

import pl.training.exercises.m6.ex09_category_composite.CatalogEntry;
import pl.training.exercises.m6.ex09_category_composite.CategoryMenu;

/**
 * Rozwiązanie: menu działa na drzewie kategorii. Struktura powstaje raz, w konwerterze, a operacje
 * ({@code productCount}, zapis menu) są rekurencją po Kompozycie, bez analizy napisów.
 */
public class CatalogCategories implements CategoryMenu {
    private final Category root;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CatalogCategories(List<CatalogEntry> entries) {
        this.root = CategoryPathConverter.toTree(entries);
    }

    @Override
    public int productCount(String path) {
        return root.find(CategoryPathConverter.segments(path)).map(Category::productCount).orElse(0);
    }

    @Override
    public String render() {
        StringBuilder out = new StringBuilder();
        root.writeSubcategories(out, 0);
        return out.toString();
    }
}
