package pl.training.workshop.m9.s01_packagebymodule.step2.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Krok 2: bez zmian. Nadal publiczne, choć z modułu korzysta już tylko {@code Loyalty}. */
public final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    public int find(String email) {
        return points.getOrDefault(email, 0);
    }

    public void save(String email, int value) {
        points.put(email, value);
    }
}
