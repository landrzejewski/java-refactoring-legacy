package pl.training.exercises.finale_returns.start.returns;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.finale_returns.start.ShopDatabase;
import pl.training.exercises.finale_returns.start.notifications.Notifier;
import pl.training.exercises.finale_returns.start.orders.OrderStatusCodes;
import pl.training.exercises.finale_returns.start.payments.RefundGateway;

/**
 * Obsługa zwrotów towaru po doręczeniu. Kod przejęty po zespole, którego już nie ma.
 *
 * <p>Regulamin zwrotów (z intranetu działu obsługi klienta):
 * <ul>
 *   <li>zwrot jest możliwy do 30 dni od doręczenia;</li>
 *   <li>do 14 dni klient dostaje pełną kwotę zapłaconą za zwracane sztuki;</li>
 *   <li>od 15 do 30 dni połowę tej kwoty pomniejszoną o 10 zł opłaty manipulacyjnej, ale nie mniej niż 0;</li>
 *   <li>klient dostaje e-mail z potwierdzeniem zwrotu.</li>
 * </ul>
 */
public class ReturnService {
    // zegar podmieniany przez testy - jedyny szew w tym obszarze
    public static Clock clock = Clock.systemDefaultZone();

    /**
     * Przyjmuje zwrot części zamówienia. Zwraca {@code "OK <kwota>"} albo kod odmowy.
     * Punkt wejścia testów - nie zmieniaj sygnatury.
     */
    public String requestReturn(String orderId, String sku, int quantity, String reason) {
        String result;
        Map<String, Object> order = ShopDatabase.ORDERS.get(orderId);
        if (order != null) {
            String status = (String) order.get("status");
            if (status.equals(OrderStatusCodes.DELIVERED) || status.equals(OrderStatusCodes.PARTIALLY_RETURNED)) {
                long days = ChronoUnit.DAYS.between((LocalDate) order.get("deliveredAt"), LocalDate.now(clock));
                if (days <= 30) {
                    Map<String, Object> line = null;
                    for (Map<String, Object> l : lines(order)) {
                        if (l.get("sku").equals(sku)) {
                            line = l;
                        }
                    }
                    if (line != null) {
                        int left = (int) line.get("quantity") - (int) line.get("returned");
                        if (quantity > 0 && quantity <= left) {
                            BigDecimal value = ((BigDecimal) line.get("unitPrice")).multiply(BigDecimal.valueOf(quantity));
                            BigDecimal refund;
                            if (days <= 14) {
                                refund = value;
                            } else {
                                refund = value.multiply(new BigDecimal("0.5")).setScale(2, RoundingMode.HALF_UP)
                                        .subtract(new BigDecimal("10.00"));
                                if (refund.signum() < 0) {
                                    refund = BigDecimal.ZERO.setScale(2);
                                }
                            }
                            if (refund.signum() > 0) {
                                RefundGateway gateway = new RefundGateway();
                                gateway.refund((String) order.get("card"), refund);
                            }
                            String returnId = "ZW-" + (ShopDatabase.RETURNS.size() + 1);
                            Notifier.returnAccepted(new ReturnRecord(returnId, orderId, (String) order.get("email"),
                                    sku, quantity, refund));
                            line.put("returned", (int) line.get("returned") + quantity);
                            boolean everything = true;
                            for (Map<String, Object> l : lines(order)) {
                                if ((int) l.get("returned") < (int) l.get("quantity")) {
                                    everything = false;
                                }
                            }
                            order.put("status", everything ? OrderStatusCodes.RETURNED : OrderStatusCodes.PARTIALLY_RETURNED);
                            Map<String, Object> row = new LinkedHashMap<>();
                            row.put("id", returnId);
                            row.put("orderId", orderId);
                            row.put("sku", sku);
                            row.put("quantity", quantity);
                            row.put("refund", refund);
                            row.put("reason", reason);
                            ShopDatabase.RETURNS.put(returnId, row);
                            result = "OK " + refund.toPlainString();
                        } else {
                            result = "INVALID_QUANTITY";
                        }
                    } else {
                        result = "UNKNOWN_PRODUCT";
                    }
                } else {
                    result = "TOO_LATE";
                }
            } else {
                result = "NOT_DELIVERED";
            }
        } else {
            result = "UNKNOWN_ORDER";
        }
        ShopDatabase.AUDIT.add("return " + orderId + " " + sku + " x" + quantity + " -> " + result);
        return result;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> lines(Map<String, Object> order) {
        return (List<Map<String, Object>>) order.get("lines");
    }
}
