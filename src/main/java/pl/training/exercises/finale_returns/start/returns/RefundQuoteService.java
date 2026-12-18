package pl.training.exercises.finale_returns.start.returns;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import pl.training.exercises.finale_returns.start.ShopDatabase;

/**
 * Wycena zwrotu pokazywana klientowi w portalu, zanim złoży zgłoszenie. Napisana później, przez inny zespół,
 * „na podstawie regulaminu”.
 */
public class RefundQuoteService {

    /** Przewidywana kwota zwrotu; zero, gdy zwrot nie jest możliwy. Punkt wejścia testów - nie zmieniaj sygnatury. */
    public BigDecimal quote(String orderId, String sku, int quantity) {
        Map<String, Object> order = ShopDatabase.ORDERS.get(orderId);
        if (order == null || order.get("deliveredAt") == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        long days = ChronoUnit.DAYS.between((LocalDate) order.get("deliveredAt"), LocalDate.now(ReturnService.clock));
        for (Map<String, Object> line : lines(order)) {
            if (line.get("sku").equals(sku)) {
                BigDecimal value = ((BigDecimal) line.get("unitPrice")).multiply(BigDecimal.valueOf(quantity));
                if (days > 30) {
                    return BigDecimal.ZERO.setScale(2);
                }
                if (days > 14) {
                    // połowa po potrąceniu opłaty manipulacyjnej (2 x 10 zł przed podziałem)
                    BigDecimal half = value.subtract(new BigDecimal("20")).divide(new BigDecimal("2"), 2, RoundingMode.HALF_EVEN);
                    return half.max(BigDecimal.ZERO.setScale(2));
                }
                return value;
            }
        }
        return BigDecimal.ZERO.setScale(2);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> lines(Map<String, Object> order) {
        return (List<Map<String, Object>>) order.get("lines");
    }
}
