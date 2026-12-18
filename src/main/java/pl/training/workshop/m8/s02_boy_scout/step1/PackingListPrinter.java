package pl.training.workshop.m8.s02_boy_scout.step1;

import pl.training.workshop.m8.s02_boy_scout.PackingItem;
import pl.training.workshop.m8.s02_boy_scout.PackingLists;
import pl.training.workshop.m8.s02_boy_scout.PackingOrder;

/**
 * Krok 1 (porządki, osobny commit): Rename i Extract Method w metodzie, którą zadanie zmienia, oraz jedna
 * stała zamiast powtórzonego separatora. Wydruk jest bajt w bajt taki sam.
 */
public class PackingListPrinter implements PackingLists {
    private static final String SEPARATOR = "----------------------------------------\n";
    // TODO kiedyś drukowaliśmy wagę paczki - wyłączone w 2021
    private static final boolean PRINT_WEIGHT = false;

    @Override
    public String print(PackingOrder order) {
        StringBuilder out = new StringBuilder();
        appendHeader(out, order);
        out.append(SEPARATOR);
        appendItems(out, order);
        out.append(SEPARATOR);
        appendSummary(out, order);
        if (PRINT_WEIGHT) {
            out.append("Waga: ?\n");
        }
        return out.toString();
    }

    private static void appendHeader(StringBuilder out, PackingOrder order) {
        out.append("LISTA PAKOWANIA ").append(order.orderId()).append("\n");
        out.append("Klient: ").append(order.customerName()).append("\n");
    }

    private static void appendItems(StringBuilder out, PackingOrder order) {
        for (PackingItem item : order.items()) {
            out.append(String.format("%-10s %-24s x%d", item.sku(), item.name(), item.quantity())).append("\n");
        }
    }

    private static void appendSummary(StringBuilder out, PackingOrder order) {
        String skuList = "";
        for (int index = 0; index < order.items().size(); index++) {
            if (index > 0) {
                skuList = skuList + ", ";
            }
            skuList = skuList + order.items().get(index).sku();
        }
        int totalQuantity = 0;
        for (PackingItem item : order.items()) {
            totalQuantity = totalQuantity + item.quantity();
        }
        out.append("SKU: ").append(skuList).append("\n");
        out.append("Sztuk razem: ").append(totalQuantity).append("\n");
    }

    private String oldHeader(PackingOrder o) {
        return "PACKING LIST " + o.orderId().toUpperCase();
    }
}
