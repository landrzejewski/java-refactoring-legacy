package pl.training.workshop.m9.s03_packages_to_modules.start.repository;

import java.util.HashMap;
import java.util.Map;

/** Tabela punktów lojalnościowych w pamięci. */
public class LoyaltyPointsRepository {
    private final Map<String, Integer> points = new HashMap<>();

    public int find(String customerId) {
        return points.getOrDefault(customerId, 0);
    }

    public void save(String customerId, int balance) {
        points.put(customerId, balance);
    }
}
