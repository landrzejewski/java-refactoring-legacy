package pl.training.workshop.m9.s01_packagebymodule.step3.loyalty;

import java.util.HashMap;
import java.util.Map;

final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    int find(String email) {
        return points.getOrDefault(email, 0);
    }

    void save(String email, int value) {
        points.put(email, value);
    }
}
