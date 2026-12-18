package pl.training.exercises.m7.ex10_warehouse_manager.start;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import pl.training.exercises.m7.ex10_warehouse_manager.Mailbox;
import pl.training.exercises.m7.ex10_warehouse_manager.StockJournal;
import pl.training.exercises.m7.ex10_warehouse_manager.Warehouse;

/**
 * Cały magazyn w jednej klasie: kartoteka, przyjęcia, kompletacja, inwentaryzacja, zamówienia uzupełniające
 * u dostawców i raport. Kartoteka to tablice {@code Object[]}, koszty w {@code double}.
 * Tu pracujesz. Nie zmieniaj tylko konstruktora i metod publicznych - to fasada, której używają testy.
 */
public class WarehouseManager implements Warehouse {
    // sku -> [sku, supplierEmail, stock (int), minLevel (int), maxLevel (int), packSize (int), unitCost (double)]
    private final Map<String, Object[]> products = new LinkedHashMap<>();
    private final Set<String> pendingReorders = new LinkedHashSet<>();
    private final Mailbox mailbox;
    private final StockJournal journal;

    public WarehouseManager(Mailbox mailbox, StockJournal journal) {
        this.mailbox = mailbox;
        this.journal = journal;
    }

    @Override
    public void addProduct(String sku, String supplierEmail, int stock, int minLevel, int maxLevel, int packSize,
                           double unitCost) {
        products.put(sku, new Object[]{sku, supplierEmail, stock, minLevel, maxLevel, packSize, unitCost});
    }

    @Override
    public void receive(String sku, int qty) {
        Object[] p = products.get(sku);
        p[2] = (int) p[2] + qty;
        journal.record("IN " + sku + " " + qty);
        // dostawa zamyka zamówienie uzupełniające, jeśli stan wrócił do minimum
        if (pendingReorders.contains(sku) && (int) p[2] >= (int) p[3]) {
            pendingReorders.remove(sku);
            journal.record("REORDER-CLOSED " + sku);
        }
    }

    @Override
    public String pick(String orderId, String sku, int qty) {
        Object[] p = products.get(sku);
        if (p == null) {
            return "ERR unknown " + sku;
        }
        if ((int) p[2] < qty) {
            return "ERR short " + sku + " " + p[2];
        }
        p[2] = (int) p[2] - qty;
        journal.record("OUT " + orderId + " " + sku + " " + qty);
        // zamówienie uzupełniające: do poziomu maksymalnego, w pełnych opakowaniach
        if ((int) p[2] < (int) p[3] && !pendingReorders.contains(sku)) {
            int missing = (int) p[4] - (int) p[2];
            int packs = (missing + (int) p[5] - 1) / (int) p[5];
            int reorder = packs * (int) p[5];
            mailbox.send((String) p[1], "Zamowienie uzupelniajace " + sku, sku + ": " + reorder + " szt.");
            pendingReorders.add(sku);
            journal.record("REORDER " + sku + " " + reorder);
        }
        return "OK";
    }

    @Override
    public int stocktake(String sku, int counted) {
        Object[] p = products.get(sku);
        int difference = counted - (int) p[2];
        p[2] = counted;
        journal.record("COUNT " + sku + " " + difference);
        // zamówienie uzupełniające: do poziomu maksymalnego, w pełnych opakowaniach
        if ((int) p[2] < (int) p[3] && !pendingReorders.contains(sku)) {
            int missing = (int) p[4] - (int) p[2];
            int packs = (missing + (int) p[5] - 1) / (int) p[5];
            int reorder = packs * (int) p[5];
            mailbox.send((String) p[1], "Zamowienie uzupelniajace " + sku, sku + ": " + reorder + " szt.");
            pendingReorders.add(sku);
            journal.record("REORDER " + sku + " " + reorder);
        }
        return difference;
    }

    @Override
    public int stock(String sku) {
        return (int) products.get(sku)[2];
    }

    @Override
    public String report() {
        StringBuilder sb = new StringBuilder("STANY\n");
        double value = 0;
        for (Object[] p : products.values()) {
            double lineValue = (int) p[2] * (double) p[6];
            value += lineValue;
            sb.append(p[0]).append(";").append(p[2]).append(";")
                    .append(String.format(Locale.ROOT, "%.2f", lineValue)).append("\n");
        }
        sb.append("wartosc: ").append(value).append("\n");
        sb.append("w zamowieniu: ").append(String.join(", ", pendingReorders)).append("\n");
        return sb.toString();
    }
}
