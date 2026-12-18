package pl.training.workshop.m3.s05_away_from_pattern.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/**
 * Krok 3 (Collapse Hierarchy): interfejs strategii i jego jedyna implementacja to jedna klasa. Port
 * {@link PaymentGateway} zostaje - on służy testom i DIP. Gdy wróci druga metoda płatności, Extract Interface
 * odtworzy Strategię jednym ruchem (refaktoryzacja do wzorca, gdy pojawi się problem).
 */
final class CardPayment {
    private final PaymentGateway gateway;

    CardPayment(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    String pay(String orderId, BigDecimal amount) {
        try {
            return orderId + " PAID " + gateway.charge(orderId, amount);
        } catch (IllegalStateException declined) {
            return orderId + " DECLINED " + declined.getMessage();
        }
    }
}
