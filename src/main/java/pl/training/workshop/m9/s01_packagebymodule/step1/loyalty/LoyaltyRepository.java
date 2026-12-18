package pl.training.workshop.m9.s01_packagebymodule.step1.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Krok 1: przeniesione do modułu {@code loyalty} bez zmian. Nadal publiczne, bo sprzedaż z niego korzysta. */
public final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    public int find(String email) {
        return points.getOrDefault(email, 0);
    }

    public void save(String email, int value) {
        points.put(email, value);
    }
}
