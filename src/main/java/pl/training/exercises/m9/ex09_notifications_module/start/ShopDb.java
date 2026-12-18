package pl.training.exercises.m9.ex09_notifications_module.start;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Wspólna baza w pamięci, tabele wierszy {@code Object[]}:
 * <ul>
 *   <li>{@code CUSTOMERS}: id -> [id, name, email, phone]</li>
 *   <li>{@code ORDERS}: id -> [id, customerId, total (BigDecimal), status (String: NEW, PAID, SHIPPED), express]</li>
 *   <li>{@code NOTIFICATIONS}: wiersze [customerId, channel, recipient, subject]</li>
 * </ul>
 */
public final class ShopDb {
    public static final Map<String, Object[]> CUSTOMERS = new LinkedHashMap<>();
    public static final Map<String, Object[]> ORDERS = new LinkedHashMap<>();
    public static final List<Object[]> NOTIFICATIONS = new ArrayList<>();

    private ShopDb() {
    }

    public static void reset() {
        CUSTOMERS.clear();
        ORDERS.clear();
        NOTIFICATIONS.clear();
    }
}
