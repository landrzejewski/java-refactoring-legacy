package pl.training.workshop.m7.s13_return_asap.step1;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s13_return_asap.CatalogItem;
import pl.training.workshop.m7.s13_return_asap.SkuSearch;

/**
 * Krok 1: pętla wyodrębniona do {@code search}, zapis do dziennika zostaje w metodzie wywołującej.
 * Dzięki temu wczesny {@code return} w kolejnych krokach nie pominie dziennika - a dziennik nadal
 * nie zapisuje się po wyjątku, tak jak w start (nie ma tu {@code finally}).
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
        return Optional.ofNullable(result);
    }

    @Override
    public int checked() {
        return checked;
    }
}
