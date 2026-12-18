package pl.training.workshop.m9.s09_modular_monolith.step2.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kopia „bazy danych” starego sklepu (jak {@code legacy/LegacyDb}): statyczne tabele wierszy {@code Object[]}
 * wspólne dla wszystkich klas. To baza integracyjna (slajd 9.6): każdy, kto zna indeks kolumny, czyta i pisze
 * każdą tabelę.
 *
 * <ul>
 *   <li>{@code PRODUCTS}: sku -> [sku, name, price (double), category (int), stock (int)]</li>
 *   <li>{@code CUSTOMERS}: id -> [id, name, email, phone, type (int), ordersCount (int)] - punkty przeniesione do
 *       tabeli modułu lojalności ({@code loyalty/PointsLedger})</li>
 *   <li>{@code ORDERS}: id -> [id, customerId, skus, quantities, total (double), status (int: 0 nowe, 1 opłacone,
 *       2 wysłane, 3 anulowane), express, gift, createdAt]</li>
 *   <li>{@code INVOICES}: numer -> [number, orderId, net, vat, gross]</li>
 * </ul>
 */
public final class LegacyDb {
    public static final Map<String, Object[]> PRODUCTS = new LinkedHashMap<>();
    public static final Map<String, Object[]> CUSTOMERS = new LinkedHashMap<>();
    public static final Map<String, Object[]> ORDERS = new LinkedHashMap<>();
    public static final Map<String, Object[]> INVOICES = new LinkedHashMap<>();
    public static final List<String> AUDIT = new ArrayList<>();

    private LegacyDb() {
    }

    public static void reset() {
        PRODUCTS.clear();
        CUSTOMERS.clear();
        ORDERS.clear();
        INVOICES.clear();
        AUDIT.clear();
    }
}
