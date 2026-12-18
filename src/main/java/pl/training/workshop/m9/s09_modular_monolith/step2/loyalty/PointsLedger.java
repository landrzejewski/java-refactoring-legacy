package pl.training.workshop.m9.s09_modular_monolith.step2.loyalty;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabela {@code loyalty_points}: saldo punktów klienta, własność modułu lojalności (slajd 9.9, etap 2).
 * Dotąd punkty były kolumną tabeli klientów, którą mógł zmienić każdy. Klucz to tylko identyfikator klienta,
 * bez więzów z tabelą klientów (slajd 9.6: na granicy modułów wystarcza identyfikator).
 *
 * <p>Klasa jest jeszcze publiczna, jak cały kod sklepu - wnętrze modułu ukrywa dopiero etap 4.
 */
public class PointsLedger {
    private final Map<String, Integer> balances = new HashMap<>();

    public int balance(String customerId) {
        return balances.getOrDefault(customerId, 0);
    }

    public void add(String customerId, int points) {
        balances.put(customerId, balance(customerId) + points);
    }

    /** Odejmuje punkty, saldo nie spada poniżej zera. */
    public void subtract(String customerId, int points) {
        balances.put(customerId, Math.max(0, balance(customerId) - points));
    }
}
