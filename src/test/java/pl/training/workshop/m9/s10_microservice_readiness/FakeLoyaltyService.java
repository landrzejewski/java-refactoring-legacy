package pl.training.workshop.m9.s10_microservice_readiness;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Usługa lojalności „po drugiej stronie sieci”, mówiąca językiem {@link LoyaltyProtocol}. Żądanie z kluczem
 * idempotentności przetwarza raz, a powtórzenie dostaje zapamiętaną odpowiedź. Żądanie bez klucza
 * ({@code -}) przetwarza za każdym razem - tak działał protokół przed dodaniem klucza.
 */
final class FakeLoyaltyService {
    private final Map<String, Integer> balances = new HashMap<>();
    private final Map<String, String> processedKeys = new HashMap<>();
    private RoundingMode rounding = RoundingMode.DOWN;
    int awardsApplied;
    int quotes;

    /** Symuluje usługę, która liczy inaczej niż moduł w procesie (np. błąd przy przepisywaniu reguły). */
    void roundHalfUp() {
        rounding = RoundingMode.HALF_UP;
    }

    int balance(String customerId) {
        return balances.getOrDefault(customerId, 0);
    }

    String handle(String request) {
        String[] parts = request.split("\\|");
        switch (parts[0]) {
            case "AWARD" -> {
                String key = parts[1];
                if (!key.equals(LoyaltyProtocol.NO_KEY) && processedKeys.containsKey(key)) {
                    return processedKeys.get(key);
                }
                int points = pointsFor(new BigDecimal(parts[3]));
                balances.merge(parts[2], points, Integer::sum);
                awardsApplied++;
                String response = LoyaltyProtocol.points(points);
                if (!key.equals(LoyaltyProtocol.NO_KEY)) {
                    processedKeys.put(key, response);
                }
                return response;
            }
            case "QUOTE" -> {
                quotes++;
                return LoyaltyProtocol.points(pointsFor(new BigDecimal(parts[2])));
            }
            default -> throw new IllegalArgumentException("nieznane żądanie: " + request);
        }
    }

    private int pointsFor(BigDecimal total) {
        return total.divide(BigDecimal.TEN, 0, rounding).intValue();
    }
}
