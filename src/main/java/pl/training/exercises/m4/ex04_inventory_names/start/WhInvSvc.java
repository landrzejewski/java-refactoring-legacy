package pl.training.exercises.m4.ex04_inventory_names.start;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

import pl.training.exercises.m4.ex04_inventory_names.CsvExport;
import pl.training.exercises.m4.ex04_inventory_names.InventoryApi;

/** Stany magazynowe. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class WhInvSvc implements InventoryApi {
    private final Map<String, StkRec> m = new TreeMap<>();

    public WhInvSvc() {
    }

    @Override
    public void receive(String art, int q) {
        StkRec r = get(art);
        r.qty += q;
    }

    @Override
    public boolean chk(String prod, int q) {
        StkRec r = m.get(prod);
        return r != null && r.qty >= q;
    }

    /** Wydanie z magazynu; zwraca, ile zostało. */
    int take(String item, int q) {
        StkRec r = get(item);
        r.qty -= q;
        return r.qty;
    }

    @Override
    public String exportCsv() {
        return CsvExport.toCsv(StkRec.class, new ArrayList<>(m.values()));
    }

    private StkRec get(String a) {
        StkRec r = m.get(a);
        if (r == null) {
            r = new StkRec(a);
            m.put(a, r);
        }
        return r;
    }
}
