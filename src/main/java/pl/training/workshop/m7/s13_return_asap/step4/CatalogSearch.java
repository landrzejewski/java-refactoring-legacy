package pl.training.workshop.m7.s13_return_asap.step4;

import java.util.List;
import java.util.Optional;

import pl.training.workshop.m7.s13_return_asap.CatalogItem;
import pl.training.workshop.m7.s13_return_asap.SkuSearch;

/**
 * Krok 4: zmienna wyniku usunięta, końcowy {@code return} zwraca wartość oznaczającą brak wyniku.
 * Po każdym {@code return} wynik jest ostateczny - nie trzeba czytać metody do końca.
 *
 * <p>Pętla zostaje pętlą. Zamiana na {@code stream().filter().map(CatalogItem::sku).findFirst()} to osobna
 * zmiana: zgubiłaby licznik {@code checked} i rzuciłaby NPE dla trafienia bez SKU (slajd 7.13).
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
        for (int i = 0; i < items.size(); i++) {
            checked++;
            if (items.get(i).matches(query)) {
                return Optional.ofNullable(items.get(i).sku());
            }
        }
        return Optional.empty();
    }

    @Override
    public int checked() {
        return checked;
    }
}
