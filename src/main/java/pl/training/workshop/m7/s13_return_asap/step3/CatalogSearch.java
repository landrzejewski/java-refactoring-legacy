package pl.training.workshop.m7.s13_return_asap.step3;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s13_return_asap.CatalogItem;
import pl.training.workshop.m7.s13_return_asap.SkuSearch;

/**
 * Krok 3: flaga {@code found} usunięta z warunku pętli. Warunek mówi już tylko, czy zostały pozycje do
 * sprawdzenia, więc pętla z ręcznie zwiększanym indeksem staje się zwykłym {@code for}.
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
        Optional<String> sku = search(query);
        searchLog.add(query);
        return sku;
    }

    private Optional<String> search(String query) {
        String result = null;
        for (int i = 0; i < items.size(); i++) {
            checked++;
            if (items.get(i).matches(query)) {
                return Optional.ofNullable(items.get(i).sku());
            }
        }
        return Optional.ofNullable(result);
    }

    @Override
    public int checked() {
        return checked;
    }
}
