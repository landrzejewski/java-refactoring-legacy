package pl.training.workshop.m9.s03_packages_to_modules.step4.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Tabela punktów lojalnościowych w pamięci. */
class LoyaltyPointsRepository {
    private final Map<String, Integer> points = new HashMap<>();

    int find(String customerId) {
        return points.getOrDefault(customerId, 0);
    }

    void save(String customerId, int balance) {
        points.put(customerId, balance);
    }
}
