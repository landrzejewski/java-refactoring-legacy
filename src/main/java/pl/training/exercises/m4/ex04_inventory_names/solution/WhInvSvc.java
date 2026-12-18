package pl.training.exercises.m4.ex04_inventory_names.solution;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

import pl.training.exercises.m4.ex04_inventory_names.CsvExport;
import pl.training.exercises.m4.ex04_inventory_names.InventoryApi;

/**
 * Rozwiązanie: nazwy lokalne i prywatne poprawione, towar ma jedną nazwę ({@code sku}), a publiczne
 * {@code chk} jest w okresie przejściowym: deleguje do {@code isAvailable} i jest {@code @Deprecated}.
 * Nazwa klasy {@code WhInvSvc} jest publiczna, więc jej zmiana wymaga osobnej migracji.
 */
public class WhInvSvc implements InventoryApi {
    private final Map<String, StockRecord> stockBySku = new TreeMap<>();

    public WhInvSvc() {
    }

    @Override
    public void receive(String sku, int quantity) {
        stockOf(sku).quantity += quantity;
    }

    /** Czy na stanie jest co najmniej {@code quantity} sztuk towaru {@code sku}. */
    public boolean isAvailable(String sku, int quantity) {
        StockRecord stock = stockBySku.get(sku);
        return stock != null && stock.quantity >= quantity;
    }

    /**
     * Stara nazwa dla zespołów spoza magazynu.
     *
     * @deprecated użyj {@link #isAvailable(String, int)}
     */
    @Deprecated
    @Override
    public boolean chk(String sku, int quantity) {
        return isAvailable(sku, quantity);
    }

    /** Wydanie z magazynu; zwraca, ile zostało. */
    int release(String sku, int quantity) {
        StockRecord stock = stockOf(sku);
        stock.quantity -= quantity;
        return stock.quantity;
    }

    @Override
    public String exportCsv() {
        return CsvExport.toCsv(StockRecord.class, new ArrayList<>(stockBySku.values()));
    }

    private StockRecord stockOf(String sku) {
        return stockBySku.computeIfAbsent(sku, StockRecord::new);
    }
}
