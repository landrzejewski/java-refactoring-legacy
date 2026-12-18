package pl.training.workshop.m8.s01b_strangler_fig;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Wspólna baza starego i nowego kodu w okresie przejściowym: cennik, zamówienia, numeracja i dziennik dostępu.
 * Dziennik zapisuje, która obsługa (np. {@code legacy}, {@code orders-v2}) wykonała operację.
 */
public final class ShopDatabase {
    private final Map<String, BigDecimal> prices = new HashMap<>();
    private final Map<String, OrderRow> orders = new LinkedHashMap<>();
    private final List<String> accessLog = new ArrayList<>();
    private int sequence;

    public void addProduct(String sku, String price) {
        prices.put(sku, new BigDecimal(price));
    }

    public BigDecimal price(String sku) {
        return prices.get(sku);
    }

    public String nextOrderId() {
        sequence++;
        return "ZAM-" + sequence;
    }

    public void save(OrderRow row) {
        orders.put(row.id(), row);
    }

    public Optional<OrderRow> order(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    public void logAccess(String handler, String operation) {
        accessLog.add(handler + " " + operation);
    }

    public List<String> accessLog() {
        return List.copyOf(accessLog);
    }
}
