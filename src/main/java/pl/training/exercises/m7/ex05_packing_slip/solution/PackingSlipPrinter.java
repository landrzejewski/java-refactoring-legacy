package pl.training.exercises.m7.ex05_packing_slip.solution;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import pl.training.exercises.m7.ex05_packing_slip.PickItem;
import pl.training.exercises.m7.ex05_packing_slip.SlipPrinter;

/**
 * Rozwiązanie: dwie fazy. Faza 1 ({@link #plan}) zamienia surowe pozycje w {@link PickingPlan}: odsiane,
 * pogrupowane po strefie, z liczbą sztuk. Faza 2 ({@link PickingPlanText}) zna tylko plan i drukuje tekst.
 */
public class PackingSlipPrinter implements SlipPrinter {

    @Override
    public String print(String orderId, List<PickItem> items) {
        return PickingPlanText.render(orderId, plan(items));
    }

    /** Faza 1. Pętla przeniesiona dosłownie: null pomijany, lista wejściowa tylko czytana. */
    private PickingPlan plan(List<PickItem> items) {
        SortedMap<String, List<PickItem>> byZone = new TreeMap<>();
        int pieces = 0;
        for (PickItem item : items) {
            if (!pickable(item)) {
                continue;
            }
            byZone.computeIfAbsent(zoneOf(item), zone -> new ArrayList<>()).add(item);
            pieces += item.quantity();
        }
        return new PickingPlan(byZone, pieces);
    }

    private static boolean pickable(PickItem item) {
        return item != null && item.sku() != null && item.quantity() > 0;
    }

    private static String zoneOf(PickItem item) {
        String zone = item.zone();
        return zone == null || zone.isBlank() ? "NIEZNANA" : zone; // magazynier pyta kierownika zmiany
    }

    /** Struktura pośrednia między fazami: strefy w kolejności alfabetycznej, w strefie kolejność z zamówienia. */
    record PickingPlan(SortedMap<String, List<PickItem>> zones, int pieces) {
        boolean isEmpty() {
            return zones.isEmpty();
        }
    }

    /** Faza 2: tylko tekst. Nowy format (etykieta, skaner) to nowa klasa obok, bez dotykania fazy 1. */
    static final class PickingPlanText {
        private PickingPlanText() {
        }

        static String render(String orderId, PickingPlan plan) {
            StringBuilder out = new StringBuilder();
            out.append("LISTA KOMPLETACYJNA ").append(orderId).append('\n');
            if (plan.isEmpty()) {
                return out.append("(brak pozycji)\n").toString();
            }
            for (Map.Entry<String, List<PickItem>> zone : plan.zones().entrySet()) {
                out.append("STREFA ").append(zone.getKey()).append('\n');
                for (PickItem item : zone.getValue()) {
                    out.append("  [ ] ").append(item.sku()).append(" x").append(item.quantity()).append('\n');
                }
            }
            return out.append("SZTUK: ").append(plan.pieces()).append('\n').toString();
        }
    }
}
