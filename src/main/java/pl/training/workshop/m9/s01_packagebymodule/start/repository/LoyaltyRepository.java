package pl.training.workshop.m9.s01_packagebymodule.start.repository;

import java.util.HashMap;
import java.util.Map;

public final class LoyaltyRepository {
    private final Map<String, Integer> points = new HashMap<>();

    public int find(String email) {
        return points.getOrDefault(email, 0);
    }

    public void save(String email, int value) {
        points.put(email, value);
    }
}
