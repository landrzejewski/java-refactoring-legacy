package pl.training.workshop.m1.s05_metrics.metrics;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Punkty zapalne (Tornhill, slajdy 1.2 i 1.5): częstotliwość zmian zestawiona ze złożonością.
 * Wynik = liczba zmian x złożoność. Plik nigdy niezmieniany nie trafia do rankingu, choćby był bardzo złożony.
 */
public final class HotspotRanking {

    /** Pozycja rankingu. */
    public record Hotspot(String file, int changes, int complexity) {
        public int score() {
            return changes * complexity;
        }
    }

    private HotspotRanking() {
    }

    /**
     * @param gitLog     historia zmian (format opisany w {@link GitLog})
     * @param complexity złożoność pliku z narzędzia (np. suma V(G)); brak w mapie = 1
     */
    public static List<Hotspot> from(String gitLog, Map<String, Integer> complexity) {
        Map<String, Integer> changes = new TreeMap<>();
        for (Set<String> commit : GitLog.commits(gitLog)) {
            commit.forEach(file -> changes.merge(file, 1, Integer::sum));
        }
        return changes.entrySet().stream()
                .map(entry -> new Hotspot(entry.getKey(), entry.getValue(), complexity.getOrDefault(entry.getKey(), 1)))
                .sorted(Comparator.comparingInt(Hotspot::score).reversed().thenComparing(Hotspot::file))
                .toList();
    }
}
