package pl.training.workshop.m8.s02_boy_scout.step3;

import java.util.List;

import pl.training.workshop.m8.s02_boy_scout.PackingItem;
import pl.training.workshop.m8.s02_boy_scout.PackingLists;
import pl.training.workshop.m8.s02_boy_scout.PackingOrder;

/**
 * Krok 3 (właściwe zadanie, osobny commit PO porządkach): linia „Pakowanie na prezent: TAK” dla zamówień
 * z {@code giftWrap}. To zmiana zachowania - ma własny test. Dzięki porządkom to dwie linie w oczywistym miejscu.
 */
public class PackingListPrinter implements PackingLists {
    private static final String SEPARATOR = "----------------------------------------\n";

    @Override
    public String print(PackingOrder order) {
        StringBuilder out = new StringBuilder();
        appendHeader(out, order);
        out.append(SEPARATOR);
        appendItems(out, order);
        out.append(SEPARATOR);
        appendSummary(out, order);
        if (order.giftWrap()) {
            out.append("Pakowanie na prezent: TAK\n");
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
        List<String> skus = order.items().stream().map(PackingItem::sku).toList();
        int totalQuantity = order.items().stream().mapToInt(PackingItem::quantity).sum();
        out.append("SKU: ").append(String.join(", ", skus)).append("\n");
        out.append("Sztuk razem: ").append(totalQuantity).append("\n");
    }
}
