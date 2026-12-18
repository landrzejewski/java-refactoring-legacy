package pl.training.workshop.m8.s02_boy_scout.start;

import pl.training.workshop.m8.s02_boy_scout.PackingItem;
import pl.training.workshop.m8.s02_boy_scout.PackingLists;
import pl.training.workshop.m8.s02_boy_scout.PackingOrder;

/**
 * Start: wydruk listy pakowania. Zadanie w tym sprincie: magazyn ma widzieć, że zamówienie trzeba zapakować
 * na prezent. Kod, który zadanie dotyka, jest nieczytelny: jednoliterowe nazwy, powtórzony separator,
 * martwy kod i ręczna pętla sklejająca listę SKU.
 */
public class PackingListPrinter implements PackingLists {
    // TODO kiedyś drukowaliśmy wagę paczki - wyłączone w 2021
    private static final boolean PRINT_WEIGHT = false;

    @Override
    public String print(PackingOrder o) {
        StringBuilder sb = new StringBuilder();
        sb.append("LISTA PAKOWANIA ").append(o.orderId()).append("\n");
        sb.append("Klient: ").append(o.customerName()).append("\n");
        sb.append("----------------------------------------\n");
        int n = 0;
        for (PackingItem i : o.items()) {
            sb.append(String.format("%-10s %-24s x%d", i.sku(), i.name(), i.quantity())).append("\n");
            n = n + i.quantity();
        }
        sb.append("----------------------------------------\n");
        String s = "";
        for (int k = 0; k < o.items().size(); k++) {
            if (k > 0) {
                s = s + ", ";
            }
            s = s + o.items().get(k).sku();
        }
        sb.append("SKU: ").append(s).append("\n");
        sb.append("Sztuk razem: ").append(n).append("\n");
        if (PRINT_WEIGHT) {
            sb.append("Waga: ?\n");
        }
        return sb.toString();
    }

    private String oldHeader(PackingOrder o) {
        return "PACKING LIST " + o.orderId().toUpperCase();
    }
}
