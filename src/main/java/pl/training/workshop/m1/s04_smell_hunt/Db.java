package pl.training.workshop.m1.s04_smell_hunt;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Statyczna „baza” sklepu, jak w ShopLegacy: rekordy to tablice {@code Object[]} z polami dostępnymi przez indeks.
 * Wspólna dla wszystkich wariantów sceny - testy czyszczą ją przed każdym przypadkiem ({@link #reset()}).
 *
 * <p>Klient: {@code {id, email, imię, typ}}, gdzie typ to {@code "VIP"} albo {@code "STANDARD"}.
 * Zamówienie: {@code {customerId, String[] skus, int[] qty, double total, boolean gift}} - format trwały.
 */
public final class Db {
    public static final Map<String, Object[]> CUSTOMERS = new HashMap<>();
    public static final Map<String, Double> PRICES = new HashMap<>();
    public static final Map<String, Object[]> ORDERS = new LinkedHashMap<>();

    private Db() {
    }

    public static double price(String sku) {
        return PRICES.get(sku);
    }

    public static void reset() {
        CUSTOMERS.clear();
        PRICES.clear();
        ORDERS.clear();
    }
}
