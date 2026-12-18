package pl.training.workshop.m7.s13_return_asap.start;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s13_return_asap.CatalogItem;
import pl.training.workshop.m7.s13_return_asap.SkuSearch;

/**
 * Start: wyszukiwanie napisane zgodnie z zasadą jednego wyjścia. Wynik żyje w zmiennej {@code result}
 * do końca metody, a pętlę zatrzymuje flaga {@code found}. Żeby ustalić, co metoda zwróci, trzeba
 * prześledzić wszystkie przypisania aż do ostatniej linii.
 */
public class CatalogSearch implements SkuSearch {
    private final List<CatalogItem> items;
    private final List<String> searchLog;
    private int checked;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CatalogSearch(List<CatalogItem> items, List<String> searchLog) {
        this.items = items;
        this.searchLog = searchLog;
    }

    @Override
    public Optional<String> firstSkuMatching(String query) {
        String result = null;
        boolean found = false;
        int i = 0;
        while (!found && i < items.size()) {
            checked++;
            if (items.get(i).matches(query)) {
                result = items.get(i).sku();
                found = true;
            }
            i++;
        }
        searchLog.add(query);
        return Optional.ofNullable(result);
    }

    @Override
    public int checked() {
        return checked;
    }
}
