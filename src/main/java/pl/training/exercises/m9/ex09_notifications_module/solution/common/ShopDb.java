package pl.training.exercises.m9.ex09_notifications_module.solution.common;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Wspólna baza w pamięci - po wydzieleniu powiadomień zostały w niej tabele modułów, których jeszcze nie
 * przeprowadzono przez etapy podziału (stan bazowy testu architektury):
 * <ul>
 *   <li>{@code CUSTOMERS}: id -> [id, name, email, phone] - właściciel: customers</li>
 *   <li>{@code ORDERS}: id -> [id, customerId, total (BigDecimal), status (String), express] - właściciel: orders</li>
 * </ul>
 * Dziennik powiadomień jest tabelą modułu {@code notifications}.
 */
public final class ShopDb {
    public static final Map<String, Object[]> CUSTOMERS = new LinkedHashMap<>();
    public static final Map<String, Object[]> ORDERS = new LinkedHashMap<>();

    private ShopDb() {
    }

    public static void reset() {
        CUSTOMERS.clear();
        ORDERS.clear();
    }
}
