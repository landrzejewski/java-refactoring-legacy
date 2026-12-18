package pl.training.workshop.m3.s01c_yagni.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s01c_yagni.CardGateway;

/**
 * Płatność kartą bez interfejsu wtyczki: interfejs z jedną implementacją, który nie służył testom ani
 * odwróceniu zależności, został wchłonięty (Inline). Port {@link CardGateway} zostaje - jego używają testy.
 * Gdy pojawi się druga metoda płatności, interfejs da się wydzielić jednym ruchem (Extract Interface).
 */
final class CardPayment {
    private final CardGateway gateway;

    CardPayment(CardGateway gateway) {
        this.gateway = gateway;
    }

    String pay(String orderId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        return "PAID " + orderId + " " + gateway.charge(orderId, amount);
    }
}
