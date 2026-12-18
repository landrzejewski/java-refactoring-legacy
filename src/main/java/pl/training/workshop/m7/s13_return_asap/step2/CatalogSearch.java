package pl.training.workshop.m7.s13_return_asap.step2;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s13_return_asap.CatalogItem;
import pl.training.workshop.m7.s13_return_asap.SkuSearch;

/**
 * Krok 2: w miejscu, w którym wynik jest ostateczny, przypisanie i ustawienie flagi zastępuje {@code return}.
 * Licznik {@code checked} jest zwiększany PRZED zwrotem, więc trafienie też jest policzone. Flaga i zmienna
 * wyniku jeszcze zostają - są już martwe, ale usuwamy je w osobnych krokach.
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
                return Optional.ofNullable(items.get(i).sku());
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
