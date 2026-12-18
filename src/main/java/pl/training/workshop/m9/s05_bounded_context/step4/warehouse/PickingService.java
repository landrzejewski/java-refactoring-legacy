package pl.training.workshop.m9.s05_bounded_context.step4.warehouse;

import java.util.LinkedHashMap;
import java.util.Map;

/** Magazyn: własny model {@link StockItem}, bez pól katalogu i księgowości. */
public class PickingService {
    private final Map<String, StockItem> items = new LinkedHashMap<>();

    public void register(String sku, int weightGrams, String location) {
        items.put(sku, new StockItem(sku, weightGrams, location));
    }

    public String label(String sku) {
        StockItem item = items.get(sku);
        return sku + " @ " + item.location() + " (" + item.weightGrams() + " g)";
    }
}
