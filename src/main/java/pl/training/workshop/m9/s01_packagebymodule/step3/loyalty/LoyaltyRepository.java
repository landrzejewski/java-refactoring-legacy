package pl.training.workshop.m9.s01_packagebymodule.step3.loyalty;

import java.util.HashMap;
import java.util.Map;

/**
 * Krok 3: wnętrze modułu, widoczne tylko w pakiecie {@code loyalty}. Teraz można zmienić sposób
 * przechowywania punktów bez pytania innych modułów.
 */
final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    int find(String email) {
        return points.getOrDefault(email, 0);
    }

    void save(String email, int value) {
        points.put(email, value);
    }
}
