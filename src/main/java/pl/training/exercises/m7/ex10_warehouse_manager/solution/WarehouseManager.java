package pl.training.exercises.m7.ex10_warehouse_manager.solution;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import pl.training.exercises.m7.ex10_warehouse_manager.Mailbox;
import pl.training.exercises.m7.ex10_warehouse_manager.StockJournal;
import pl.training.exercises.m7.ex10_warehouse_manager.Warehouse;

/**
 * Rozwiązanie: zamówienia uzupełniające wydzielone do {@link ReorderPolicy} (Extract Class, Move Method dla obu
 * kopii reguły, Move Field dla {@code pendingReorders}). {@code WarehouseManager} zostaje fasadą o tym samym
 * interfejsie publicznym i deleguje w tych samych miejscach, w których stał przeniesiony kod.
 *
 * <p>Przyjęcia, kompletacja, inwentaryzacja i raport zostały na miejscu: nie dotyczy ich najbliższa zmiana,
 * więc ich wydzielanie dziś nic nie daje. Kartoteka dalej to {@code Object[]}, a koszty {@code double} -
 * to osobne kroki.
 */
public class WarehouseManager implements Warehouse {
    // sku -> [sku, supplierEmail, stock (int), minLevel (int), maxLevel (int), packSize (int), unitCost (double)]
    private final Map<String, Object[]> products = new LinkedHashMap<>();
    private final StockJournal journal;
    private final ReorderPolicy reorders;

    public WarehouseManager(Mailbox mailbox, StockJournal journal) {
        this.journal = journal;
        this.reorders = new ReorderPolicy(mailbox, journal);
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
        reorders.afterDelivery(sku, p);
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
        reorders.afterStockChange(sku, p);
        return "OK";
    }

    @Override
    public int stocktake(String sku, int counted) {
        Object[] p = products.get(sku);
        int difference = counted - (int) p[2];
        p[2] = counted;
        journal.record("COUNT " + sku + " " + difference);
        reorders.afterStockChange(sku, p);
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
        sb.append("w zamowieniu: ").append(String.join(", ", reorders.pending())).append("\n");
        return sb.toString();
    }
}
