package pl.training.workshop.m9.s10_microservice_readiness.step2.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Tabela punktów - własne dane modułu lojalności, niewidoczne poza nim. */
class PointsLedger {
    private final Map<String, Integer> balances = new HashMap<>();

    int balance(String customerId) {
        return balances.getOrDefault(customerId, 0);
    }

    void add(String customerId, int points) {
        balances.put(customerId, balance(customerId) + points);
    }
}
