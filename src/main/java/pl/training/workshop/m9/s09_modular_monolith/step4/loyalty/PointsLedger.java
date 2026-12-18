package pl.training.workshop.m9.s09_modular_monolith.step4.loyalty;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabela {@code loyalty_points}: saldo punktów klienta, własność modułu lojalności (slajd 9.9, etap 2).
 * Dotąd punkty były kolumną tabeli klientów, którą mógł zmienić każdy. Klucz to tylko identyfikator klienta,
 * bez więzów z tabelą klientów (slajd 9.6: na granicy modułów wystarcza identyfikator).
 *
 * <p>Krok 4 (ochrona granic): klasa i jej metody są pakietowe - wnętrza modułu nie widzi nikt poza nim.
 */
class PointsLedger {
    private final Map<String, Integer> balances = new HashMap<>();

    int balance(String customerId) {
        return balances.getOrDefault(customerId, 0);
    }

    void add(String customerId, int points) {
        balances.put(customerId, balance(customerId) + points);
    }

    /** Odejmuje punkty, saldo nie spada poniżej zera. */
    void subtract(String customerId, int points) {
        balances.put(customerId, Math.max(0, balance(customerId) - points));
    }
}
