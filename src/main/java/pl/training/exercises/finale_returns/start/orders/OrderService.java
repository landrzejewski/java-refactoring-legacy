package pl.training.exercises.finale_returns.start.orders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.finale_returns.start.ShopDatabase;

/**
 * Moduł zamówień: właściciel tabeli {@code ORDERS}.
 *
 * <p>Publiczne operacje tej klasy są używane przez testy ćwiczenia końcowego - nie zmieniaj ich sygnatur.
 */
public class OrderService {

    /** Rejestruje opłacone zamówienie. Punkt wejścia testów - nie zmieniaj sygnatury. */
    public void registerPaid(String orderId, String email, String card, List<OrderLineInput> lines) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (OrderLineInput line : lines) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sku", line.sku());
            row.put("quantity", line.quantity());
            row.put("unitPrice", line.unitPrice());
            row.put("returned", 0);
            rows.add(row);
        }
        Map<String, Object> order = new LinkedHashMap<>();
        order.put("id", orderId);
        order.put("email", email);
        order.put("card", card);
        order.put("status", OrderStatusCodes.PAID);
        order.put("deliveredAt", null);
        order.put("lines", rows);
        ShopDatabase.ORDERS.put(orderId, order);
    }

    /** Oznacza zamówienie jako doręczone w podanym dniu. Punkt wejścia testów - nie zmieniaj sygnatury. */
    public void markDelivered(String orderId, LocalDate deliveredAt) {
        Map<String, Object> order = ShopDatabase.ORDERS.get(orderId);
        order.put("status", OrderStatusCodes.DELIVERED);
        order.put("deliveredAt", deliveredAt);
    }

    /** Status zamówienia w postaci kodu. Punkt wejścia testów - nie zmieniaj sygnatury. */
    public String statusOf(String orderId) {
        Map<String, Object> order = ShopDatabase.ORDERS.get(orderId);
        return order == null ? "UNKNOWN" : (String) order.get("status");
    }
}
