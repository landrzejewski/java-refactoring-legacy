package pl.training.workshop.m9.s01_boundaries.step3.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Księga punktów programu lojalnościowego: saldo każdego klienta. Dane należą do modułu lojalności. */
public class PointsLedger {
    private final Map<String, Integer> balances = new HashMap<>();

    public int balanceOf(String customerId) {
        return balances.getOrDefault(customerId, 0);
    }

    public void add(String customerId, int points) {
        balances.merge(customerId, points, Integer::sum);
    }
}
