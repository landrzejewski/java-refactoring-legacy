package pl.training.exercises.m7.ex05_packing_slip.start;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import pl.training.exercises.m7.ex05_packing_slip.PickItem;
import pl.training.exercises.m7.ex05_packing_slip.SlipPrinter;

/**
 * Lista kompletacyjna. Jedna pętla jednocześnie odsiewa złe pozycje, grupuje po strefie i liczy sztuki,
 * a druga drukuje. Tu pracujesz. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj.
 */
public class PackingSlipPrinter implements SlipPrinter {

    @Override
    public String print(String orderId, List<PickItem> items) {
        StringBuilder out = new StringBuilder();
        out.append("LISTA KOMPLETACYJNA ").append(orderId).append('\n');
        Map<String, List<PickItem>> byZone = new TreeMap<>();
        int pieces = 0;
        for (int i = 0; i < items.size(); i++) {
            PickItem item = items.get(i);
            if (item == null || item.sku() == null || item.quantity() <= 0) {
                continue;
            }
            String zone = item.zone();
            if (zone == null || zone.isBlank()) {
                zone = "NIEZNANA"; // magazynier pyta kierownika zmiany
            }
            List<PickItem> list = byZone.get(zone);
            if (list == null) {
                list = new ArrayList<>();
                byZone.put(zone, list);
            }
            list.add(item);
            pieces += item.quantity();
        }
        if (byZone.isEmpty()) {
            out.append("(brak pozycji)\n");
            return out.toString();
        }
        for (Map.Entry<String, List<PickItem>> e : byZone.entrySet()) {
            out.append("STREFA ").append(e.getKey()).append('\n');
            for (PickItem item : e.getValue()) {
                out.append("  [ ] ").append(item.sku()).append(" x").append(item.quantity()).append('\n');
            }
        }
        out.append("SZTUK: ").append(pieces).append('\n');
        return out.toString();
    }
}
